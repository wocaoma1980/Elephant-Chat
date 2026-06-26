package handler

import (
	"crypto/aes"
	"crypto/cipher"
	"encoding/hex"
	"encoding/json"
	"fmt"
	"log"
	"net/http"

	"github.com/apache/rocketmq-client-go/v2"
	"github.com/go-proxy/db"
	"github.com/go-proxy/entity"
	"github.com/go-proxy/entity/gen"
	"github.com/go-proxy/logger"
	"github.com/go-proxy/utility"
	"github.com/go-proxy/service"

	chatv1 "github.com/go-proxy/entity/v1"
	"google.golang.org/protobuf/proto"
)

type ChatMessageHandler struct {
}

func decryptcgpt(key, iv, encryptedData string) (string, error) {
	keyBytes, err := hex.DecodeString(key)
	if err != nil {
		return "", err
	}
	ivBytes, err := hex.DecodeString(iv)
	if err != nil {
		return "", err
	}
	ciphertext, err := hex.DecodeString(encryptedData)
	if err != nil {
		return "", err
	}

	block, err := aes.NewCipher(keyBytes)
	if err != nil {
		return "", err
	}

	if len(ciphertext) < aes.BlockSize {
		return "", fmt.Errorf("ciphertext too short")
	}

	if len(ciphertext)%aes.BlockSize != 0 {
		return "", fmt.Errorf("ciphertext is not a multiple of the block size")
	}

	mode := cipher.NewCBCDecrypter(block, ivBytes)
	mode.CryptBlocks(ciphertext, ciphertext)

	// Remove padding
	paddingLen := int(ciphertext[len(ciphertext)-1])
	plaintext := ciphertext[:len(ciphertext)-paddingLen]

	return string(plaintext), nil
}

func (handler ChatMessageHandler) ChatMessageFunction(p *rocketmq.Producer, rq *db.RocketMQ, body []byte, c *http.Request) {

	var sv service.RocketService
	msgs := &entity.TwoDTO{}
	msg := &entity.ChatDTO{}
	// key := os.Getenv("AES_KEY")
	// plaintext := DecryptAES([]byte(key), string(e.Data))

	var protochat chatv1.ChatMessage
	if err := proto.Unmarshal(body, &protochat); err != nil {

		// http.Error(w, "invalid protobuf: "+err.Error(), http.StatusBadRequest)
		return
	}

	payloadJSON := protochat.GetPayload()
	socketJSON := protochat.GetPayloadsocket()
	var jsondata entity.ChatDTO
	if err := json.Unmarshal([]byte(socketJSON), &jsondata); err != nil {
		log.Print("invalid JSON: " + err.Error())
		return
	}

	_ = json.Unmarshal([]byte(payloadJSON), &msg)
	log.Print("print data start")
	log.Print(msgs)
	// jsondata := msgs.Socket

	// msg := msgs.Json
	// log.Print("Json Data")
	// log.Print(msg)

	// log.Print("proto frontend data")
	// log.Print(protodata)
	jsonfrontend, _ := json.Marshal(jsondata)
	protomsg := &gen.ChatDTOProto{

		Touid:   &msg.ChannelId,
		Content: &msg.Content,
		Uid:     &msg.Uid,
		Receive: &msg.Receive,
		Type:    &msg.Type,
	}
	log.Print("Proto Message Content")
	// log.Print(protomsg)
	data, _ := proto.Marshal(protomsg)

	if msg.Receive == 1 {
		key := "0102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f20"
		iv := "0102030405060708090a0b0c0d0e0f10"
		// encryptedData := "c473565ac0995eeff0feb3e7e5d26d788e4e0c39677fa4287ae0d8a3c26ac44326713d2711802e7788a7738a3542fba3737908440c9e429663535aaff3d7531e"
		decrypted, err := decryptcgpt(key, iv, msg.Touid)

		if err != nil {
			log.Print(err)
		}
		decrypteddata := entity.DecryptData{}

		_ = json.Unmarshal([]byte(decrypted), &decrypteddata)
		if decrypteddata.Username == "" {
			decrypteddata.Username = decrypteddata.Realname
		}
		log.Print("frontendapi " + decrypteddata.Username + " " + decrypteddata.Realname)
		jsondata.Touid = decrypteddata.Username
		jsonfrontend, _ := json.Marshal(jsondata)
		status := "200"
		code := "S0000"
		message := msg.Uid
		solution := decrypteddata.Username
		errs := "test"
		accesstoken := "test"
		apiname := "test"
		responseproto := &gen.ResponseDataDTOProto{
			Httpstatus:  &status,
			Messagecode: &code,
			Message:     &message,
			Solution:    &solution,
			Error:       &errs,
			Data:        jsonfrontend,
			Accesstoken: &accesstoken,
			Apiname:     &apiname,
		}
		response, _ := proto.Marshal(responseproto)

		_ = sv.SentResponseMessageProtoTrace("frontendsocketapi", p, rq, response)

	} else {
		status := "200"
		code := "S0000"
		message := msg.Touid
		solution := msg.Uid
		errs := "test"
		accesstoken := "test"
		apiname := "test"
		responseproto := &gen.ResponseDataDTOProto{
			Httpstatus:  &status,
			Messagecode: &code,
			Message:     &message,
			Solution:    &solution,
			Error:       &errs,
			Data:        jsonfrontend,
			Accesstoken: &accesstoken,
			Apiname:     &apiname,
		}
		response, _ := proto.Marshal(responseproto)

		_ = sv.SentResponseMessageProtoTrace("backendsocketapi", p, rq, response)

	}

	status := "200"
	code := "S0000"
	message := "Input check success"
	solution := "test"
	errs := "test"
	accesstoken := "test"
	apiname := "test"
	responseproto := &gen.ResponseDataDTOProto{
		Httpstatus:  &status,
		Messagecode: &code,
		Message:     &message,
		Solution:    &solution,
		Error:       &errs,
		Data:        data,
		Accesstoken: &accesstoken,
		Apiname:     &apiname,
	}
	response, _ := proto.Marshal(responseproto)

	if msg.Type == "message" {
		traceID := sv.SentResponseMessageForTrace("chatmessageapi", p, rq, response)
		logGatewayChatMessage(c, traceID, jsondata)
	}

	// --------------------------------------------------------------------
	// var sv service.RocketService
	// decoded, err := base64.StdEncoding.DecodeString(string(body))
	// if err != nil {
	// 	return
	// }
	// msg := &gen.ChatDTOProto{}

	// if err := proto.Unmarshal(decoded, msg); err != nil {
	// 	// http.Error(w, "Failed to deserialize message", http.StatusInternalServerError)
	// 	return
	// }

}

func logGatewayChatMessage(c *http.Request, traceID string, m entity.ChatDTO) {
	ip := ""
	if c != nil {
		ip = c.RemoteAddr
	}
	content := utility.ChatContentForLog(m.Content)
	if r := []rune(content); len(r) > 2000 {
		content = string(r[:2000])
	}
	line, err := json.Marshal(map[string]interface{}{
		"traceId":    traceID,
		"uid":        m.Uid,
		"touid":      m.Touid,
		"receive":    m.Receive,
		"type":       m.Type,
		"customerId": m.Uid,
		"csid":       0,
		"rid":        "",
		"ip":         ip,
		"channelId":  m.ChannelId,
		"content":    content,
	})
	if err != nil {
		return
	}
	logger.ChatLog.Sugar().Infof("chat - %s", string(line))
}

