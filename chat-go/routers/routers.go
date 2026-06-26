package routers

import (
	"github.com/apache/rocketmq-client-go/v2"
	"github.com/go-socket/db"

	"github.com/gorilla/mux"
)

type Router struct {
	Producer *rocketmq.Producer
}

func NewCreate() *Router {
	returnvalue := new(Router)
	p := db.InitRocketMQServer()
	returnvalue.Producer = p
	return returnvalue

}

// var routerfunction routerfucntion.RouterFunction

func (router *Router) AllRoutes() *mux.Router {

	route := mux.NewRouter()

	//connect with redis and rocket
	//r := db.InitRedis()

	//404 noroute handler
	// route.NoRoute(middleware.NotFoundHandler())

	//Chat (testing only remove later)
	// var chatHandler handler.ChatHandler
	// route.GET("/chat/index", chatHandler.Index)
	// route.POST("/chat/messagechat", chatHandler.MessageHandler(p, rq))
	// route.POST("/chat/messagelist", chatHandler.MessageListHandler(p, rq))
	// route.POST("/chat/joingroup", chatHandler.JoinGroup(p, rq))
	// route.POST("/chat/leavegroup", chatHandler.LeaveGroup(p, rq))

	// //User Handler

	// route.GET("/user/testregister", userHandler.RegisterTest)
	// route.GET("/user/testlogin", userHandler.LoginTest)

	// route.POST("/user/login", userHandler.Login(p, rq))
	// route.POST("/user/logout", userHandler.Logout(p, rq))
	// route.HandleFunc("/user/register", muxhandler).Methods("POST");
	// route.HandleFunc("/user/login", router.loginhandler).Methods("POST");
	// route.HandleFunc("/pk10/express", router.Betexpress).Methods("POST");
	// route.HandleFunc("/pk10/doublesidesway", router.BetDoublesidesway).Methods("POST");
	// route.HandleFunc("/pk10/choosenumber", router.BetChooseNumber).Methods("POST");
	// route.HandleFunc("/pk10/sumnumbers", router.BetSumNumbers).Methods("POST");
	// route.HandleFunc("/drawresult", router.DrawResult).Methods("POST");
	// route.HandleFunc("/userbalance", router.userBalance).Methods("POST");
	// route.HandleFunc("/useracc", router.userAcc).Methods("POST");
	// route.HandleFunc("/cancel", router.cencelParameter).Methods("POST");

	// route.HandleFunc("/sendmessage")

	// route.POST("/user/register", userHandler.RegisterUser(p, rq))
	// route.GET("/user/userProfile", userHandler.UserProfile(p, rq))
	// route.POST("/user/createProfile", userHandler.RegisterUserProfile(p, rq))
	// route.POST("/user/updateProfile", userHandler.RegisterUserProfile(p, rq))
	// route.GET("/user/forgetPasswordByMobile/:phone", userHandler.PasswordRecoveryByMobile(p, rq))
	// route.GET("/user/forgetPasswordByMail/:email", userHandler.PasswordRecoveryByMail(p, rq))
	// route.GET("/user/otpConfirm/:otp_code/:servicecode", userHandler.OTPConfirm(p, rq))
	// route.GET("/user/resendOTP", userHandler.ResendOTP(p, rq))
	// route.POST("/user/changePassword", userHandler.ChangePassword(p, rq))
	// route.GET("/user/findUserByUserName/:username", userHandler.FindUserByUserName(p, rq))
	// route.GET("/user/findUserByMobile/:phone", userHandler.FindUserByMobile(p, rq))

	// //Friend Handler
	// var friendHandler handler.FriendHandler
	// route.GET("/friend/findFriendsRequest", friendHandler.FindFriendRequestByUserId(p, rq))
	// //route.GET("/friend/findFriendsRequestSent", friendHandler.FindFriendRequestSentByUserId(p, rq))
	// route.GET("/friend/findFriends", friendHandler.FindFriendsByUserId(p, rq))
	// route.POST("/friend/addFriend", friendHandler.SendFriendRequest(p, rq))
	// route.GET("/friend/friendInfo/:friendid", friendHandler.CheckProfile(p, rq))
	// route.GET("/friend/friendsearch/:searchname", friendHandler.SearchFriendsByName(p, rq))

	// //Group Handler
	// var groupHandler handler.GroupHandler
	// route.POST("/group/creategroup", groupHandler.CreateGroup(p, rq))
	// route.POST("/group/deletegroup", groupHandler.DeleteGroup(p, rq))
	// route.POST("/group/addgroupmember", groupHandler.AddMemberintoGroup(p, rq))
	// route.POST("/group/getgroupinfo", groupHandler.GetGroupInfo(p, rq))
	// route.POST("/group/removegroupmember", groupHandler.RemoveGroupMember(p, rq))
	// route.POST("/group/setgroupforbidden", groupHandler.SetGroupForbidden(p, rq))
	// route.POST("/group/setgroupname", groupHandler.SetGroupName(p, rq))
	// route.POST("/group/getgroupmemberlist", groupHandler.GetGroupMemberList(p, rq))
	//  route.GET("/group/getmygrouplist", groupHandler.GetMyGroupList(p, rq))
	//  route.POST("/group/joingroup", groupHandler.JoinGroup(p, rq))
	//  route.POST("/group/leavegroup", groupHandler.LeaveGroup(p, rq))

	// //Notification Handler
	// var notiHandler handler.NotificationHandler
	// route.GET("/noti/notilist", notiHandler.GetNotificationList(p, rq))
	return route
}

//	func muxhandler (w http.ResponseWriter, r *http.Request){
//		p := db.InitRocketMQServer()
//		rq := &db.RocketMQ{}
//		rq.Producer = p
//		body, _ := io.ReadAll(r.Body);
//		userHandler.RegisterUser(p, rq, body, r);
//	}

// func (goriila *router) betexpress(w http.ResponseWriter, r *http.Request){
// 	// p := db.InitRocketMQServer()
// 	rq.Producer = goriila.Producer
// 	// rq.Producer = p
// 	body, _ := io.ReadAll(r.Body);
// 	pk10Handler.BetPk10Express(goriila.Producer, &rq, body, r);
// }
