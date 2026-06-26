package com.dv16888.www.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.dv16888.www.commandpattern.MessageTag;
import com.dv16888.www.service.CustomUserDetailsService;
@Configuration
public class RocketConfig {
 	public static String NAME_SERVER;
	public static final String TOPIC = "chat";
	public static final String TOPIC2 ="chatmessagesocket";

//	public static final String REGISTER = "register";
	
//	public static final String PK10EXPRESS = "pk10express";
//	public static final String DRAWRESULT = "drawresult";
	public static final String TAGS = MessageTag.chatmessageapi.concat("||").concat(MessageTag.joinapi).concat("||").concat(MessageTag.leaveapi).concat("||").concat(MessageTag.backendsocketapi).concat("||").concat(MessageTag.frontendsocketapi);
	public static final String TAGS2 = MessageTag.backendsocketapi.concat("||").concat(MessageTag.frontendsocketapi);
	
//	public static final String TAGS = LOGINTAG.concat("||").concat(LOGOUTTAG).concat("||").concat(REGISTERTAG)
//			.concat("||").concat(FRIENDLISTTAG).concat("||").concat(FRIENDREQUESTLISTTAG).concat("||")
//			.concat(ADDFRIENDTAG).concat("||").concat(FINDFRIENDTAG).concat("||").concat(FRIENDSINFOTAG).concat("||")
//			.concat(FRIENDSNOTICETAG).concat("||").concat(CREATEGROUPTAG)
//			.concat("||").concat(GETGROUPTAG).concat("||").concat(GETGROUPMEMBERLISTTAG).concat("||")
//			.concat(MYGROUPLISTTAG).concat("||").concat(REMOVEMEMBERTAG).concat("||").concat(ADDGROUPMEMBERTAG)
//			.concat("||").concat(SETGROUPNAMETAG).concat("||").concat(SETGROUPANNOUNCEMENTTAG).concat("||")
//			.concat(REMOVEFRIENDSTAG).concat("||").concat(SETGROUPFORBIDDENTAG).concat("||").concat(SETGROUPNOTICETAG)
//			.concat("||").concat(SENDGROUPMESSAGECHECKTAG).concat("||").concat(SETGROUPAVATARTAG).concat("||")
//			.concat(CREATEUPDATEPROFILETAG).concat("||").concat(PASSWORDRECOVERBYMOBILETAG).concat("||")
//			.concat(PASSWORDRECOVERYBYMAIL).concat("||").concat(OTPCONFIRMTAG).concat("||").concat(RESENDOTPTAG)
//			.concat("||").concat(CHANGEPASSWORDTAG).concat("||").concat(NOTIFICATIONLISTTAG).concat("||")
//			.concat(JOINGROUP).concat("||").concat(SENDTEXTMESSAGE).concat("||").concat(LOADTEXTPRIVATEMESSAGE)
//			.concat("||").concat(USERPROFILETAG).concat("||").concat(LEAVEGROUP).concat("||").concat(GETGROUPLIST)
//			.concat("||").concat(GROUPNOTICE).concat("||").concat(GROUPAVATAR).concat("||").concat(LEAVEANDDELETEGROUP);
	public static final String CONSUMER = "chat-consumer-groups";
	public static final String CONSUMER2 = "chatmsgsocket-consumer-groups";
	
//	@Bean(name = "userdetailservice")
//	public UserDetailsService userDetailsService() {
//		return new CustomUserDetailsService();
//	}
	@Value("${rocketmq.name-server}")
    public void setNameServer(String nameServer) {
        RocketConfig.NAME_SERVER = nameServer;
    }
	
}

