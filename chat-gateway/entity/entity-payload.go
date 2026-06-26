package entity

type ChatDTO struct {
	Touid     string `json:"touid" binding:"required"`
	Content   string `json:"content" binding:"required"`
	Receive   int32  `json:"receive" binding:"required"`
	Uid       string `json:"uid" binding:"required"`
	Type      string `json:"type" binding:"required"`
	ChannelId string `json:"channelId" binding:"required"`
}

type TwoDTO struct {
	Json   ChatDTO `json:"json" binding:"required"`
	Proto  []int   `json:"proto"`
	Socket ChatDTO `json:"socket"`
}
type DecryptData struct {
	Username string `json:"username" binding:"required"`
	Realname string `json:"realname" binding:"required"`
}
