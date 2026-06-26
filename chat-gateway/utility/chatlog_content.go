package utility

import (
	"bytes"
	"compress/gzip"
	"encoding/base64"
	"io"
	"unicode/utf8"
)

// ChatContentForLog decodes base64+gzip chat payloads (typical prefix "H4sI") for human-readable logs.
// If decoding fails or input is not gzip, s is returned unchanged.
func ChatContentForLog(s string) string {
	if s == "" {
		return s
	}
	raw, err := base64.StdEncoding.DecodeString(s)
	if err != nil {
		return s
	}
	if len(raw) < 2 || raw[0] != 0x1f || raw[1] != 0x8b {
		return s
	}
	gr, err := gzip.NewReader(bytes.NewReader(raw))
	if err != nil {
		return s
	}
	defer gr.Close()
	out, err := io.ReadAll(gr)
	if err != nil {
		return s
	}
	t := string(out)
	if utf8.ValidString(t) {
		return t
	}
	return s
}
