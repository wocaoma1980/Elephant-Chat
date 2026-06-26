package db

import (
	"context"
	"fmt"
	"log"
	"net"
	"os"
	"strings"
	"sync"

	// "github.com/apache/rocketmq-client-go/v2"
	"github.com/apache/rocketmq-client-go/v2"
	"github.com/apache/rocketmq-client-go/v2/primitive"
	"github.com/apache/rocketmq-client-go/v2/producer"
	"github.com/google/uuid"
	// "github.com/apache/rocketmq-client-go/v2/producer"
)

type RocketMQ struct {
	Producer *rocketmq.Producer
}

// rocketmq-client-go only accepts IP literals (or http(s) URLs) for namesrv, not Docker DNS names.
func resolveRocketMQNamesrv(raw string) (string, error) {
	raw = strings.TrimSpace(raw)
	if raw == "" {
		return "", fmt.Errorf("ROCKET_URL is empty")
	}
	lower := strings.ToLower(raw)
	if strings.HasPrefix(lower, "http://") || strings.HasPrefix(lower, "https://") {
		return raw, nil
	}
	host, port, err := net.SplitHostPort(raw)
	if err != nil {
		return "", fmt.Errorf("ROCKET_URL %q: need host:port: %w", raw, err)
	}
	if ip := net.ParseIP(host); ip != nil {
		return net.JoinHostPort(ip.String(), port), nil
	}
	ips, err := net.LookupHost(host)
	if err != nil {
		return "", fmt.Errorf("resolve %q: %w", host, err)
	}
	if len(ips) == 0 {
		return "", fmt.Errorf("no addresses for %q", host)
	}
	pick := ips[0]
	for _, a := range ips {
		if pa := net.ParseIP(a); pa != nil && pa.To4() != nil {
			pick = a
			break
		}
	}
	return net.JoinHostPort(pick, port), nil
}

// Producer Configuration
func InitRocketMQServer() *rocketmq.Producer {
	resolved, err := resolveRocketMQNamesrv(os.Getenv("ROCKET_URL"))
	if err != nil {
		log.Fatalf("ERROR: %v", err)
	}
	log.Printf("INFO: RocketMQ namesrv: %s", resolved)
	p, err := rocketmq.NewProducer(
		producer.WithNsResolver(primitive.NewPassthroughResolver([]string{resolved})),
		producer.WithRetry(2),
		/*
			producer.WithQueueSelector(producer.NewManualQueueSelector()),
			producer.WithCredentials(primitive.Credentials{
				AccessKey: "RocketMQ",
				SecretKey: "12345678",
			}),
			producer.WithNamespace("namespace"),
		*/
	)
	if err != nil {
		log.Fatalf("ERROR: rocketmq producer is not created.: %s", err.Error())
	}
	log.Println("INFO: rocketmq well initialized.")
	if err = p.Start(); err != nil {
		log.Fatalf("ERROR: starting producer error: %s", err.Error())
	}
	return &p
}

// Public Messaging with topic
func (rocket *RocketMQ) CreateTopicMessage(topic string, message []byte) *primitive.Message {
	msg := &primitive.Message{
		Topic: topic,
		Body:  message,
	}
	ensureTraceID(msg)
	return msg
}

func ensureTraceID(msg *primitive.Message) string {
	if msg == nil {
		return ""
	}
	if v := msg.GetProperty("traceId"); v != "" {
		return v
	}
	id := uuid.NewString()
	msg.WithProperty("traceId", id)
	return id
}

// producer to send sync message
func (rocket *RocketMQ) SendSyncMessage(p rocketmq.Producer, msg *primitive.Message) {
	traceID := ensureTraceID(msg)
	msg.WithShardingKey("topickey") //Change later
	_, err := p.SendSync(context.Background(), msg)
	if err != nil {
		log.Printf("ERROR: send sync message error traceId=%s: %s\n", traceID, err.Error())
	} else {
		log.Printf("INFO: send sync message success traceId=%s. Topic:%s, Tag:%s", traceID, msg.Topic, msg.GetTags())
	}
	/*err = p.Shutdown()
	if err != nil {
		log.Printf("ERROR: shutdown producer error: %s", err.Error())
	}*/
}

// producer to send async message
func (rocket *RocketMQ) SendAsyncMessage(p rocketmq.Producer, msg *primitive.Message) {
	traceID := ensureTraceID(msg)
	//msg.WithShardingKey("topickey") //Change later
	var wg sync.WaitGroup
	wg.Add(1)
	f := func(ctx context.Context, result *primitive.SendResult, e error) {
		if e != nil {
			log.Printf("ERROR: receive async message error traceId=%s: %s\n", traceID, e.Error())
		} else {
			log.Printf("INFO: send async message success traceId=%s", traceID)
		}
		wg.Done()
	}
	err := p.SendAsync(context.Background(), f, msg)
	if err != nil {
		log.Printf("ERROR: send async message error traceId=%s: %s\n", traceID, err.Error())
	} else {
		log.Printf("INFO: send async message queued traceId=%s. Topic:%s, Tag:%s", traceID, msg.Topic, msg.GetTags())
	}
	// log.Printf("test %s\n", msg)
	wg.Wait()
	/*
		err = p.Shutdown()
		if err != nil {
			log.Printf("ERROR: shutdown producer error: %s", err.Error())
		}
	*/
}

// producer to send oneway message
func (rocket *RocketMQ) SendOneWayMessage(p rocketmq.Producer, msg *primitive.Message) {
	traceID := ensureTraceID(msg)
	msg.WithShardingKey("topickey") //Change later
	err := p.SendOneWay(context.Background(), msg)
	if err != nil {
		log.Printf("ERROR: send oneway message error traceId=%s: %s\n", traceID, err.Error())
	} else {
		log.Printf("INFO: send oneway message success traceId=%s. Topic:%s, Tag:%s", traceID, msg.Topic, msg.GetTags())
	}
	/*err = p.Shutdown()
	if err != nil {
		log.Printf("ERROR: shutdown producer error: %s", err.Error())
	}*/
}
