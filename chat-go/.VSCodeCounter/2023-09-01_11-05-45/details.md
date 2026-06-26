# Details

Date : 2023-09-01 11:05:45

Directory /home/projects/kline_apigateway

Total : 76 files,  7861 codes, 653 comments, 821 blanks, all 9335 lines

[Summary](results.md) / Details / [Diff Summary](diff.md) / [Diff Details](diff-details.md)

## Files
| filename | language | code | comment | blank | total |
| :--- | :--- | ---: | ---: | ---: | ---: |
| [.env](/.env) | Properties | 6 | 7 | 0 | 13 |
| [db/redis.go](/db/redis.go) | Go | 30 | 1 | 5 | 36 |
| [db/rocketmq.go](/db/rocketmq.go) | Go | 73 | 28 | 9 | 110 |
| [go.mod](/go.mod) | Go Module File | 70 | 0 | 5 | 75 |
| [go.sum](/go.sum) | Go Checksum File | 246 | 0 | 1 | 247 |
| [handler/chat.go](/handler/chat.go) | Go | 305 | 42 | 10 | 357 |
| [handler/chatinputcheck.go](/handler/chatinputcheck.go) | Go | 117 | 16 | 5 | 138 |
| [handler/friend.go](/handler/friend.go) | Go | 386 | 32 | 12 | 430 |
| [handler/friendinputcheck.go](/handler/friendinputcheck.go) | Go | 38 | 9 | 4 | 51 |
| [handler/global.go](/handler/global.go) | Go | 28 | 1 | 2 | 31 |
| [handler/group.go](/handler/group.go) | Go | 589 | 71 | 12 | 672 |
| [handler/groupinputcheck.go](/handler/groupinputcheck.go) | Go | 80 | 11 | 8 | 99 |
| [handler/inputcheck.go](/handler/inputcheck.go) | Go | 330 | 24 | 13 | 367 |
| [handler/notification.go](/handler/notification.go) | Go | 63 | 10 | 6 | 79 |
| [handler/tokenandidcheck.go](/handler/tokenandidcheck.go) | Go | 20 | 7 | 5 | 32 |
| [handler/user.go](/handler/user.go) | Go | 661 | 103 | 20 | 784 |
| [main.go](/main.go) | Go | 24 | 29 | 6 | 59 |
| [message/message.go](/message/message.go) | Go | 41 | 5 | 5 | 51 |
| [middleware/404Handler.go](/middleware/404Handler.go) | Go | 25 | 1 | 4 | 30 |
| [middleware/authMiddleware.go](/middleware/authMiddleware.go) | Go | 46 | 3 | 5 | 54 |
| [resources/en.json](/resources/en.json) | JSON | 49 | 0 | 0 | 49 |
| [resources/zh.json](/resources/zh.json) | JSON | 49 | 0 | 0 | 49 |
| [routers/routers.go](/routers/routers.go) | Go | 52 | 9 | 10 | 71 |
| [server/producers/producer.go](/server/producers/producer.go) | Go | 21 | 6 | 6 | 33 |
| [server/websocket/websocket.go](/server/websocket/websocket.go) | Go | 54 | 5 | 9 | 68 |
| [service/rocketservice.go](/service/rocketservice.go) | Go | 39 | 8 | 7 | 54 |
| [service/userservice.go](/service/userservice.go) | Go | 139 | 10 | 18 | 167 |
| [spec/addmemberintogrouprequest.pb.go](/spec/addmemberintogrouprequest.pb.go) | Go | 127 | 8 | 19 | 154 |
| [spec/addmemberintogrouprequest.proto](/spec/addmemberintogrouprequest.proto) | Protocol Buffers | 6 | 0 | 3 | 9 |
| [spec/chat.proto](/spec/chat.proto) | Protocol Buffers | 26 | 0 | 4 | 30 |
| [spec/chatroom.proto](/spec/chatroom.proto) | Protocol Buffers | 9 | 0 | 3 | 12 |
| [spec/creategrouprequest.pb.go](/spec/creategrouprequest.pb.go) | Go | 135 | 8 | 20 | 163 |
| [spec/creategrouprequest.proto](/spec/creategrouprequest.proto) | Protocol Buffers | 7 | 0 | 3 | 10 |
| [spec/createupdateprofilerequest.pb.go](/spec/createupdateprofilerequest.pb.go) | Go | 206 | 8 | 28 | 242 |
| [spec/createupdateprofilerequest.proto](/spec/createupdateprofilerequest.proto) | Protocol Buffers | 15 | 0 | 3 | 18 |
| [spec/deletegrouprequest.pb.go](/spec/deletegrouprequest.pb.go) | Go | 118 | 8 | 18 | 144 |
| [spec/deletegrouprequest.proto](/spec/deletegrouprequest.proto) | Protocol Buffers | 5 | 0 | 3 | 8 |
| [spec/getgroupinfo.pb.go](/spec/getgroupinfo.pb.go) | Go | 118 | 8 | 18 | 144 |
| [spec/getgroupinfo.proto](/spec/getgroupinfo.proto) | Protocol Buffers | 5 | 0 | 3 | 8 |
| [spec/inputcheckerror.pb.go](/spec/inputcheckerror.pb.go) | Go | 182 | 9 | 27 | 218 |
| [spec/inputcheckerror.proto](/spec/inputcheckerror.proto) | Protocol Buffers | 9 | 0 | 4 | 13 |
| [spec/joinorleavegroup.pb.go](/spec/joinorleavegroup.pb.go) | Go | 127 | 8 | 19 | 154 |
| [spec/joinorleavegroup.proto](/spec/joinorleavegroup.proto) | Protocol Buffers | 6 | 0 | 1 | 7 |
| [spec/loginregisterrequest.pb.go](/spec/loginregisterrequest.pb.go) | Go | 188 | 8 | 26 | 222 |
| [spec/loginregisterrequest.proto](/spec/loginregisterrequest.proto) | Protocol Buffers | 13 | 0 | 3 | 16 |
| [spec/makefriendrequest.pb.go](/spec/makefriendrequest.pb.go) | Go | 136 | 8 | 20 | 164 |
| [spec/makefriendrequest.proto](/spec/makefriendrequest.proto) | Protocol Buffers | 7 | 0 | 2 | 9 |
| [spec/message.pb.go](/spec/message.pb.go) | Go | 278 | 9 | 38 | 325 |
| [spec/message.proto](/spec/message.proto) | Protocol Buffers | 20 | 0 | 2 | 22 |
| [spec/person.proto](/spec/person.proto) | Protocol Buffers | 17 | 0 | 7 | 24 |
| [spec/post.proto](/spec/post.proto) | Protocol Buffers | 16 | 0 | 2 | 18 |
| [spec/removegroupmember.pb.go](/spec/removegroupmember.pb.go) | Go | 126 | 8 | 19 | 153 |
| [spec/removegroupmember.proto](/spec/removegroupmember.proto) | Protocol Buffers | 6 | 0 | 3 | 9 |
| [spec/response.pb.go](/spec/response.pb.go) | Go | 186 | 8 | 26 | 220 |
| [spec/response.proto](/spec/response.proto) | Protocol Buffers | 13 | 0 | 1 | 14 |
| [spec/rocketmqmessage.pb.go](/spec/rocketmqmessage.pb.go) | Go | 224 | 8 | 30 | 262 |
| [spec/rocketmqmessage.proto](/spec/rocketmqmessage.proto) | Protocol Buffers | 17 | 0 | 3 | 20 |
| [spec/setgroupforbidden.pb.go](/spec/setgroupforbidden.pb.go) | Go | 128 | 8 | 19 | 155 |
| [spec/setgroupforbidden.proto](/spec/setgroupforbidden.proto) | Protocol Buffers | 6 | 0 | 3 | 9 |
| [spec/setgroupname.pb.go](/spec/setgroupname.pb.go) | Go | 126 | 8 | 19 | 153 |
| [spec/setgroupname.proto](/spec/setgroupname.proto) | Protocol Buffers | 6 | 0 | 3 | 9 |
| [spec/user.pb.go](/spec/user.pb.go) | Go | 863 | 14 | 114 | 991 |
| [spec/user.proto](/spec/user.proto) | Protocol Buffers | 71 | 0 | 9 | 80 |
| [utility/aes256.go](/utility/aes256.go) | Go | 59 | 2 | 17 | 78 |
| [utility/authenticationutil.go](/utility/authenticationutil.go) | Go | 31 | 3 | 7 | 41 |
| [utility/datetimeutil.go](/utility/datetimeutil.go) | Go | 20 | 2 | 5 | 27 |
| [utility/fileutil.go](/utility/fileutil.go) | Go | 41 | 21 | 5 | 67 |
| [utility/i18n.go](/utility/i18n.go) | Go | 24 | 3 | 7 | 34 |
| [utility/inputcheckutil.go](/utility/inputcheckutil.go) | Go | 120 | 35 | 18 | 173 |
| [utility/md5hashing.go](/utility/md5hashing.go) | Go | 26 | 0 | 6 | 32 |
| [utility/passwordutil.go](/utility/passwordutil.go) | Go | 60 | 11 | 11 | 82 |
| [utility/requestWriter.go](/utility/requestWriter.go) | Go | 27 | 2 | 6 | 35 |
| [views/chat.html](/views/chat.html) | HTML | 53 | 0 | 3 | 56 |
| [views/login.html](/views/login.html) | HTML | 99 | 0 | 9 | 108 |
| [views/logintest.html](/views/logintest.html) | HTML | 73 | 0 | 6 | 79 |
| [views/register.html](/views/register.html) | HTML | 99 | 0 | 9 | 108 |

[Summary](results.md) / Details / [Diff Summary](diff.md) / [Diff Details](diff-details.md)