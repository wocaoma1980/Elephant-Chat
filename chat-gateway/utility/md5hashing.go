package utility

import (
	"bytes"
	"crypto/md5"
	"encoding/hex"
)

type MD5Hashing struct {
}

func NewMD5Hashing() (rcvr *MD5Hashing) {
	rcvr = &MD5Hashing{}
	return
}

func (rcvr *MD5Hashing) Encode(password string, salt string) string {
	hasher := md5.New()
	hasher.Write([]byte(salt))
	hasher.Write([]byte(password))
	hash_pwd := hex.EncodeToString(hasher.Sum(nil))
	return hash_pwd
}

func (rcvr *MD5Hashing) IsEqualPassword(password string, hashPassword string, salt string) bool {
	hasher := md5.New()
	hasher.Write([]byte(salt))
	hasher.Write([]byte(password))
	hash_pwd := hex.EncodeToString(hasher.Sum(nil))
	return (bytes.Equal([]byte(hash_pwd), []byte(hashPassword)))
}
