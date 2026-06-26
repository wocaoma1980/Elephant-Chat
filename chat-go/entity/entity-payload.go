package entity

type RegisterBody struct {
	Email       string `json:"email" binding:"required"`
	PhoneNumber string `json:"phonenumber" binding:"required"`
	Password    string `json:"password" binding:"required"`
	IpAddress   string `json:"ipaddress" binding:"required"`
	DeviceId    string `json:"deviceid" binding:"required"`
	Os          string `json:"os" binding:"required"`
	Language    string `json:"language" binding:"required"`
}
type ResponseBody struct {
	ClientId string `json:"clientid" binding:"required"`
	// Id 				string 					`json:"id" binding:"required"`
	MessageCode string `json:"messagecode" binding:"required"`
	HttpStatus  string `json:"httpstatus" binding:"required"`
	Message     string `json:"message" binding:"required"`
	Solution    string `json:"solution" binding:"required"`
	Error       string `json:"error" binding:"required"`
	Data        []byte `json:"data" binding:"required"`
	AccessToken string `json:"accesstoken" binding:"required"`
	Apiname     string `json:"apiname" binding:"required"`
}

type BetPK10 struct {
	PlaywayId int        `json:"playwayid" binding:"required"`
	IdObjects []IdObject `json:"idObjects" binding:"required"`
}

type IdObject struct {
	Bet     string `json:"bet" binding:"required"`
	Amount  int    `json:"amount" binding:"required"`
	Pk      string `json:"pk" binding:"required"`
	OrderId string `json:"orderid" binding:"required"`
}

type DrawResult struct {
	DrawResult []string `json:"drawResult" binding:"required"`
	PeriodNo   string   `json:"periodNo" binding:"required"`
}
type BalanceAndUseraccDto struct {
	Userid string `json:"userid" binding:"required"`
}
type CencelDTO struct {
	Orderid string `json:"orderid" binding:"required"`
}
type LoginDTO struct {
	// userid: '1706762363-1796778962',
	//  username: 'testuser10',
	//  salt: 'Hjotyg',
	//  password: 'd4b7aa8e0e8241dd57cc1ec555da659683b41c73',
	//  phonenumber: '0912345678',
	//  email: 'testuser10@kkstar.org',
	//  nickname: 'testuser10',
	//  country: 'MM',
	//  picture: '/img/default.jpg',
	//  profileurl: '/profile/url10',
	//  parent_id: 1,
	//  agent_id: 1,
	//  rate: 0,
	//  is_test: 1,
	//  tick: 5,
	//  enable: 1,
	Userid      int    `json:"userid" binding:"required"`
	Username    string `json:"username" binding:"required"`
	Salt        string `json:"salt"`
	Nickname    string `json:"nickname"`
	Phonenumber string `json:"phonenumber"`
	Email       string `json:"email"`
}
type ChatDTO struct {
	Touid   string `json:"touid" binding:"required"`
	Content string `json:"content" binding:"required"`
	Receive int32  `json:"receive" binding:"required"`
	Uid     string `json:"uid" binding:"required"`
	Type    string `json:"type" binding:"required"`
	Toall   int    `json:"toall" binding:"required"`
}
type JoinDTO struct {
	Userid      string `json:"userid" binding:"required"`
	IP          string `json:"ip"`
	Jointype    string `json:"jointype" binding:"required"`
	PhoneNumber string `json:"phonenumber" `
	Username    string `json:"username" `
	Realname    string `json:"realname"`
	Data        string `json:"data" binding:"required"`
}
type DecryptData struct {
	Username string `json:"username" binding:"required"`
	Realname string `json:"realname" binding:"required"`
}
type LeaveDTO struct {
	Customerid string `json:"customerid" binding:"required"`
}
type TwoDTO struct {
	Json  ChatDTO `json:"json" binding:"required"`
	Proto []int   `json:"proto" binding:"required"`
}

// optional string id = 1; // client id
// required string messageCode=2; //message code 'I0001' I for input, E for error,S for success
// required string httpStatus=3; //client or server httpstatus
// required string message=4;//success or fail messaage
// optional string try=5;//solution if occur error
// optional bytes err=6; //set input check error
// optional bytes obj = 7; //set request data
// optional string accessToken = 8; //accessToken
// required string protoType = 9; //login,register,user,friend,follower or group
