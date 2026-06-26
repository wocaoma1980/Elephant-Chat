package logger

import (
	"os"
	"path/filepath"
	"runtime"
	"strconv"
	"strings"
	"time"

	"github.com/lestrrat-go/file-rotatelogs"
	"go.uber.org/zap"
	"go.uber.org/zap/zapcore"
)

// Log is the application logger (level-split files + stdout).
var Log *zap.Logger

// ChatLog mirrors Java logger "chat.user_message": only the chat appender (messages use "chat - …" like the PatternLayout).
var ChatLog *zap.Logger

// Init matches Java log4j2.xml: LOG_DIR/logs/{debug,info,warn,error,chat}, Asia/Yangon line timestamps,
// calendar dated files (%Y-%m-%d in Asia/Yangon), 100MB same-day parts, 7d retention (env overridable),
// stable current file via symlink (Linux/macOS; on Windows set LOG_USE_SYMLINK=1 if symlinks allowed).
// Archived same-day parts use ".1", ".2", … after the ".log" (Log4j uses "-1" before ".log"; behavior is equivalent).
func Init(serviceName string) {
	logDir := os.Getenv("LOG_DIR")
	if logDir == "" {
		logDir = "logs"
	}

	maxAge := 7
	if v := os.Getenv("LOG_RETENTION_DAYS"); v != "" {
		if n, err := strconv.Atoi(v); err == nil && n > 0 {
			maxAge = n
		}
	}

	maxMB := 100
	if v := os.Getenv("LOG_MAX_SIZE_MB"); v != "" {
		if n, err := strconv.Atoi(v); err == nil && n > 0 {
			maxMB = n
		}
	}

	loc := yangonLocation()
	// Same idea as Java TimeZone.setDefault(Asia/Yangon): time.Now() for the rest of the process.
	time.Local = loc

	yangonTime := func(t time.Time, enc zapcore.PrimitiveArrayEncoder) {
		enc.AppendString(t.In(loc).Format("2006-01-02 15:04:05.000"))
	}

	encoderConfig := zapcore.EncoderConfig{
		TimeKey:          "ts",
		LevelKey:         "level",
		NameKey:          "logger",
		CallerKey:        "caller",
		MessageKey:       "msg",
		StacktraceKey:    "stacktrace",
		LineEnding:       zapcore.DefaultLineEnding,
		EncodeLevel:      padLevel5,
		EncodeTime:       yangonTime,
		EncodeDuration:   zapcore.StringDurationEncoder,
		EncodeCaller:     zapcore.ShortCallerEncoder,
		ConsoleSeparator: " ",
	}

	for _, sub := range []string{"debug", "info", "warn", "error", "chat"} {
		_ = os.MkdirAll(filepath.Join(logDir, sub), 0755)
	}

	prefix := serviceName
	debugW := newDailyRotateSink(logDir, "debug", prefix+"-debug", loc, maxAge, maxMB)
	infoW := newDailyRotateSink(logDir, "info", prefix+"-info", loc, maxAge, maxMB)
	warnW := newDailyRotateSink(logDir, "warn", prefix+"-warn", loc, maxAge, maxMB)
	errW := newDailyRotateSink(logDir, "error", prefix+"-error", loc, maxAge, maxMB)
	chatW := newDailyRotateSink(logDir, "chat", "chat-message", loc, maxAge, maxMB)

	debugCore := zapcore.NewCore(
		zapcore.NewConsoleEncoder(encoderConfig),
		debugW,
		exactLevel(zapcore.DebugLevel),
	)
	infoCore := zapcore.NewCore(
		zapcore.NewConsoleEncoder(encoderConfig),
		infoW,
		exactLevel(zapcore.InfoLevel),
	)
	warnCore := zapcore.NewCore(
		zapcore.NewConsoleEncoder(encoderConfig),
		warnW,
		exactLevel(zapcore.WarnLevel),
	)
	errCore := zapcore.NewCore(
		zapcore.NewConsoleEncoder(encoderConfig),
		errW,
		zap.LevelEnablerFunc(func(l zapcore.Level) bool { return l >= zapcore.ErrorLevel }),
	)
	stdoutCore := zapcore.NewCore(
		zapcore.NewConsoleEncoder(encoderConfig),
		zapcore.AddSync(os.Stdout),
		zapcore.DebugLevel,
	)

	Log = zap.New(
		zapcore.NewTee(debugCore, infoCore, warnCore, errCore, stdoutCore),
		zap.AddCaller(),
		zap.AddStacktrace(zapcore.ErrorLevel),
	)

	chatCfg := encoderConfig
	chatCfg.CallerKey = ""
	ChatLog = zap.New(
		zapcore.NewCore(
			zapcore.NewConsoleEncoder(chatCfg),
			chatW,
			zapcore.InfoLevel,
		),
		zap.WithCaller(false),
	)
}

// padLevel5 approximates Log4j2 %-5level (fixed width 5, uppercase).
func padLevel5(l zapcore.Level, enc zapcore.PrimitiveArrayEncoder) {
	s := strings.ToUpper(l.String())
	for len(s) < 5 {
		s += " "
	}
	if len(s) > 5 {
		s = s[:5]
	}
	enc.AppendString(s)
}

func newDailyRotateSink(logDir, subdir, baseName string, loc *time.Location, maxAgeDays, maxMB int) zapcore.WriteSyncer {
	pattern := filepath.Join(logDir, subdir, baseName+`-%Y-%m-%d.log`)
	opts := []rotatelogs.Option{
		rotatelogs.WithLocation(loc),
		rotatelogs.WithRotationTime(24 * time.Hour),
		rotatelogs.WithRotationSize(int64(maxMB) * 1024 * 1024),
		rotatelogs.WithMaxAge(time.Duration(maxAgeDays) * 24 * time.Hour),
	}
	link := filepath.Join(logDir, subdir, baseName+`.log`)
	if runtime.GOOS != "windows" || os.Getenv("LOG_USE_SYMLINK") == "1" {
		opts = append(opts, rotatelogs.WithLinkName(link))
	}
	rl, err := rotatelogs.New(pattern, opts...)
	if err != nil {
		panic("logger: rotatelogs: " + err.Error())
	}
	return zapcore.AddSync(rl)
}

func exactLevel(l zapcore.Level) zapcore.LevelEnabler {
	return zap.LevelEnablerFunc(func(lv zapcore.Level) bool { return lv == l })
}

func yangonLocation() *time.Location {
	loc, err := time.LoadLocation("Asia/Yangon")
	if err != nil {
		return time.FixedZone("MMT", 6*3600+30*60)
	}
	return loc
}

// Sync flushes buffers; call before process exit.
func Sync() {
	if Log != nil {
		_ = Log.Sync()
	}
	if ChatLog != nil {
		_ = ChatLog.Sync()
	}
}
