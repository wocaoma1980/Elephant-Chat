package utility

import (
	"crypto/aes"
	"crypto/cipher"
	"encoding/base64"
	"errors"
)

type AES256 struct {
	secretKey string
	iv        string
}

func NewAES256() *AES256 {
	return &AES256{
		secretKey: "kline@ccessKey2023_5_27 09:31:10",
		iv:        "skgItImChatn0fishingHe==",
	}
}

func (a *AES256) Encrypt(strToEncrypt string) (string, error) {
	key := []byte(a.secretKey)
	iv, err := base64.StdEncoding.DecodeString(a.iv)
	if err != nil {
		return "", err
	}

	block, err := aes.NewCipher(key)
	if err != nil {
		return "", err
	}

	ciphertext := make([]byte, aes.BlockSize+len(strToEncrypt))
	copy(ciphertext[:aes.BlockSize], iv)

	mode := cipher.NewCBCEncrypter(block, iv)
	mode.CryptBlocks(ciphertext[aes.BlockSize:], []byte(strToEncrypt))

	return base64.StdEncoding.EncodeToString(ciphertext), nil
}

func (a *AES256) Decrypt(strToDecrypt string) (string, error) {
	key := []byte(a.secretKey)
	iv, err := base64.StdEncoding.DecodeString(a.iv)
	if err != nil {
		return "", err
	}

	block, err := aes.NewCipher(key)
	if err != nil {
		return "", err
	}

	ciphertext, err := base64.StdEncoding.DecodeString(strToDecrypt)
	if err != nil {
		return "", err
	}

	if len(ciphertext) < aes.BlockSize {
		return "", errors.New("ciphertext too short")
	}

	mode := cipher.NewCBCDecrypter(block, iv)

	// CryptBlocks can work in-place if the two arguments are the same.
	mode.CryptBlocks(ciphertext[aes.BlockSize:], ciphertext[aes.BlockSize:])

	// Unpad
	padding := ciphertext[len(ciphertext)-1]
	if padding < 1 || padding > aes.BlockSize {
		return "", errors.New("invalid padding")
	}
	ciphertext = ciphertext[:len(ciphertext)-int(padding)]

	return string(ciphertext), nil
}
