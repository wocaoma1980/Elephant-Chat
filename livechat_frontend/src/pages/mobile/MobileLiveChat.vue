<template>
  <div id="weblivechatmain" ref="liveChatScrollContainer">
    <div class="weblivechat">
      <!-- <div v-if="welcomeMsg" class="weblivechatheader">
        <GoBack /> -->
      <!-- <img src="../assets/images/homepage/profile_1.png" alt="" /> -->
      <!-- <span class="lefttext">{{ username }}</span> -->
      <!-- </div> -->
      <div class="livebodymain">
        <div class="boxone">
          <!-- <img src="../assets/images/homepage/profile_1.png" alt="" /> -->
          <div class="boxonemessage">
            <div>
              <span class="time"
                >{{ companyName || $t("message.chatCustomerService") }}
              </span>
            </div>
            <p class="welcometext" v-if="welcomeMsg">
              {{ welcomeMsg }}
            </p>
            <!-- liststyle -->
            <div
              v-else
              id="editor"
              class="col-sm-10"
              style="font-size: medium; padding: 0"></div>

            <!-- defaultstyle -->
            <!-- <div id="default-style" style="padding:0;font-size:medium;">
                  <div class="ql-editor" contenteditable="false"><ol style="padding:15px;"><li style="text-align: justify;padding: 0px 5px;margin-bottom: 10px;background:#FFFF00;">
                    <span contenteditable="false"></span >您好，欢迎来到在線客服，很高兴为您服务。我们将在几分钟内回答您需要了解的所有内容</li>
                    <li style="text-align: justify;padding: 0px 5px;background:#FFFF00;"><span class="ql-ui" contenteditable="false"></span>您好，欢迎来到在線客服，很高兴为您服务。我们将在几分钟内回答您需要了解的所有内容</li>
                    </ol></div>
                </div> -->
          </div>
        </div>
        <div v-if="faq" class="web-service-content">
          <div
            class="web-service-class"
            v-for="(item, index) in faq"
            :key="'faq' + index"
            @click="handleService(item)"
          >
            {{ item }}
          </div>
        </div>
        <!-- <div v-else class="web-service-content">
          <div
            class="web-service-class"
            @click="handleService($t('message.increasePoints'))"
          >
            {{ $t("message.increasePoints") }}
          </div>
          <div
            class="web-service-class"
            @click="handleService($t('message.reducePoints'))"
          >
            {{ $t("message.reducePoints") }}
          </div>
          <div
            class="web-service-class"
            @click="handleService($t('message.problemGame'))"
          >
            {{ $t("message.problemGame") }}
          </div>
          <div
            class="web-service-class"
            @click="handleService($t('message.otherQuestions'))"
          >
            {{ $t("message.otherQuestions") }}
          </div>
        </div> -->

        <div
          v-for="(chat, chatIndex) in chats"
          :class="[chat.receive === 1 ? 'web-livechat-right' : 'boxone']"
        >
          <div :class="[chat.receive === 1 ? 'web-right-message-body' : '']">
            <div
              :class="[chat.receive === 1 ? 'web-right-message-area' : 'boxonemessage']"
            >
              <div v-if="chat.receive === 0">
                <span class="time">{{ operatorName }} {{ chat.currentTime }}</span>
              </div>
              <div v-if="chat.receive === 1">
                <span class="web-right-message-time">{{ chat.currentTime }}</span>
              </div>
              <!-- {{ chat?.message }} -->
              <p
                v-if="chat?.message"
                :class="[
                  chat.receive === 1 ? 'web-right-message-content' : 'welcometext',
                ]"
                class=""

                
                
                
              >
              <!-- v-html="chat.message"  -->
                {{ chat.message }}
              </p>
              <div
                v-if="chat?.photos?.length > 0"
                v-for="(image, index) in chat.photos"
                :key="index"
                class="image-preview"
              >
                <img
                  :src="image"
                  alt="Preview"
                  class="preview"
                  @click="() => showImg(chatIndex)"
                />
              </div>
            </div>
          </div>
        </div>
        <div class="tmp-images">
          <div v-for="(image, index) in images" :key="index" class="image-preview">
            <img :src="image" alt="Preview" class="preview" />
            <img
              src="../assets/images/livechat/close.webp"
              alt=""
              class="removeImage"
              @click="removeImage(index)"
            />
            <!-- <span class="removeImage" @click="removeImage(index)">x</span> -->
          </div>
          <canvas ref="canvas" width="800" height="600" style="display: none"></canvas>
        </div>
        <div class="typing-indicator-container" v-if="adminIsTyping">
          <TypingIndicator />
        </div>
        <div style="height: 100px"></div>
      </div>
      <div v-if="newMsgFlg" class="new-msg" @click="liveChatScrollTop()">
        <i class="bi bi-arrow-down-square-fill"></i> {{ $t("message.newMessage") }}
      </div>
      <div class="emoji-container">
        <EmojiPicker v-show="showEmojiDialog" @select="onSelectEmoji" />
      </div>

      <div class="web-livechat-footer">
        <div class="upload-icon">
          <i class="bi bi-paperclip" @click="openFileInput"></i>
          <input
            type="file"
            @change="handleFileUpload"
            ref="fileInput"
            multiple
            style="display: none"
          />
        </div>
        <div class="text-input">
          <input
            v-model="text"
            :placeholder="$t('message.plzenter')"
            @input="onChangeMessage()"
            @keyup.enter="send()"
          />
        </div>
        <div class="emoji-btn-icon">
          <i class="bi bi-emoji-smile" @click="openEmojiIcon"></i>
        </div>
        <div class="send-btn" @click="send()" :disabled="isDisabledSendBtn">
          {{ $t("message.send") }}
        </div>
      </div>
    </div>
  </div>
  <vue-easy-lightbox
    :visible="visibleRef"
    :imgs="selectedFile"
    :index="indexRef"
    @hide="onHide"
  ></vue-easy-lightbox>
</template>

<script>
import axios from "axios";
import pako from "pako";
import CryptoJS from "crypto-js";
import EmojiPicker from "vue3-emoji-picker";
import "/src/assets/js/custom/protobuf.js";
import { Centrifuge } from "centrifuge";
import VueEasyLightbox from "vue-easy-lightbox";
import TypingIndicator from "@/components/TypingIndicator.vue";
import Quill from "quill";
import api from "../api";
import "vue3-emoji-picker/css";

export default {
  components: { VueEasyLightbox, TypingIndicator, EmojiPicker },
  data() {
    return {
      ipa: "",
      originalImages : [],
      aeskey: "",
      text: "",
      chats: [],
      visibleRef: false,
      indexRef: 0,
      selectedFile: [],
      downloadFile: [],
      message: "",
      encryptedData: "",
      receive: 0,
      centrifuge: null,
      sub: null,
      each: null,
      channel: "chat:",
      lang: localStorage.getItem("lang") ? localStorage.getItem("lang") : "en",
      username: "",
      realname: "",
      phone: "",
      operatorName: null,
      currentTime: "",
      showTime: "",
      imageDataUrl: "",
      imageQueue: [],
      loadingCount: 0,
      images: [],
      visible: false,
      imageList: [],
      isDisabledSendBtn: false,
      isTyping: false,
      adminIsTyping: false,
      newMsgFlg: false,
      welcomeMsg: null,
      companyName: null,
      faq: null,
      showEmojiDialog: false,
      quillContent: "",
      quicks: [],
      protoJson: `package entity;
					           syntax = "proto3";
					           //respone proto
					           message ChatDTOProto {
					   optional string touid = 1;
					   optional string content = 2;
					   optional int32 receive = 3;
					   optional string uid = 4;
					   optional string type = 5;
					   optional string chattime = 6;
					   }
					           `,
      enckey: "5158635710824916",
      
    };
  },
  async mounted() {
    document.addEventListener("click", this.handleImageDownload);
    // console.log("Referrer URL:", document.referrer);
    const quill = new Quill("#editor", {
      modules: {},
      readOnly: true,
      // theme: 'snow',
    });
    this.each = crypto.randomUUID(); //uuid for each client
    await this.setData(quill);
    if (this.$route.query?.userData) {
      this.setPreviousChatMsg();
    }
    await this.getip();
    const langvar = localStorage.getItem("lang");
    if (this?.$i18n?.locale && langvar) {
      this.$i18n.locale = langvar;
    }
    this.lang = this?.$i18n?.locale;
    this.$refs.liveChatScrollContainer.addEventListener("scroll", this.handleScroll);
    setTimeout(() => {
      this.startConnect();
    }, 1000);
    this.setupPasteHandler();
    this.fetchData(); // Fetch data immediately on mount
    this.intervalId = setInterval(this.fetchData, 3000); 
  },
  methods: {

    fetchData() {
      
    },
    async getip() {
     //const ipall = await axios.get(`https://api.ipify.org?format=json`);
     //const ipall = await axios.get(`https://ipinfo.io/json`);
     
      //console.log(ipall.data.ip)
      this.ipa = "";
     
    },
    async getkeyaes() {
      console.log("-------this.each", this.each);
      const res = await axios.get(
        `${api.customerServiceUrl}/client/sessions?channelId=${this.each}`
      );
      this.aeskey = res?.data?.aestoken;
      //console.log(this.aeskey)
    },
    async encryptData(str) {
      if (!this.aeskey) {
        await this.getkeyaes();
      }
      if (this.aeskey) {
        console.log(' encrypt------');
        return CryptoJS.AES.encrypt(str, this.aeskey).toString();
      } else {
        return null;
      }
    },
    async decryptData(str) {
      if (!this.aeskey) { 
        await this.getkeyaes();
      }
      if (this.aeskey) {
        const bytes = CryptoJS.AES.decrypt(str, this.aeskey);
        const decryptedData = bytes.toString(CryptoJS.enc.Utf8);
        return decryptedData;
      }else {
        return null;
      }
    },
    async encryptCode(str) {
      return CryptoJS.AES.encrypt(str, this.enckey).toString();
    },
    async decryptCode(str) {
      const bytes = await CryptoJS.AES.decrypt(str, this.enckey);
      const decryptedData = await bytes.toString(CryptoJS.enc.Utf8);
      return decryptedData;
    },
    async setData(quill) {
      const res = await this.getWelcomeMsg();
      if (res?.data) {
        this.faq = [];
        res?.data?.quicks?.map((dist) => {
          if (dist && !this.startsWithSpaceThenCharacter(dist)) {
            this.faq.push(dist);
          }
        });
        // this.welcomeMsg = null;
        this.quillContent = res.data?.welcomemessage;
        if (res.data?.welcomemessage) {
          quill.setContents(JSON.parse(res.data?.welcomemessage));
        }

        if (res.data?.companyname) {
          this.companyName = res.data.companyname;
        }
      }

      const index = this;
      Object.keys(this.$route.query).map(async (key) => {
        if (this.$route.query[key]) {
          if (key === "channel") {
            this.$route.query[key] === "hl9999" || this.$route.query[key] === "stock" || this.$route.query[key] === "sso"
              ? (index[key] = this.$route.query[key] + "chat:")
              : "chat:";
          } else if (key === "userData") {
            // const decodeStr = this.decodeBase64Unicode(this.$route.query[key]);
            // const userData = await this.decryptCode(decodeStr);
            // const temp = JSON.parse(userData);
            // Object.keys(temp).map((dist) => {
            //   if (dist === "lang") {
            //     this.lang = temp.lang;
            //   } else if (dist === "username") {
            //     this.username = temp.username;
            //   } else if (dist === "realname") {
            //     this.realname = temp.realname;
            //   } else if (dist === "phone") {
            //     this.phone = temp.phone;
            //   } else if (dist === "ipa") {
            //     this.ipa = temp.ipa;
            //   }
            // });
          }
          else if (key === "query") {
            const query = atob(this.$route.query[key]);
            const temp = JSON.parse(query);
            temp?.map((dist) => {
              if (
                dist?.config_name === "customer_service_company_name" &&
                dist?.config_value
              ) {
                this.companyName = dist.config_value;
              } else if (
                dist?.config_name === "customer_service_welcome_message" &&
                dist?.config_value
              ) {
                this.welcomeMsg = dist.config_value;
              } else if (
                dist?.config_name === "customer_service_faq" &&
                dist?.config_value
              ) {
                this.faq = JSON.parse(dist.config_value);
              }
            });
          } else {
            index[key] = this.$route.query[key];
          }
          localStorage.setItem(key, this.$route.query[key]);
        }
      });
    },
    decodeBase64Unicode(base64) {
      try {
        let binaryString = atob(base64);
        let binaryLength = binaryString.length;
        let bytes = new Uint8Array(binaryLength);
        for (let i = 0; i < binaryLength; i++) {
            bytes[i] = binaryString.charCodeAt(i);
        }
        let decodedString = new TextDecoder().decode(bytes);
        return decodedString;
      } catch (error) {
        console.error('Failed to decode Base64 string:', error);
        return null;
      }
    },
    formatTime(date = null) {
      let now = new Date();
      if (date) {
        now = new Date(date);
      }
      // Format the time with AM/PM indicator
      const hours = now.getHours();
      const minutes = now.getMinutes();
      const ampm = hours >= 12 ? "PM" : "AM";
      const formattedHours = hours % 12 || 12;
      const formattedTime = `${this.pad(formattedHours)}:${this.pad(minutes)} ${ampm}`;
      return formattedTime;
    },
    formatShowTime(date = null) {
      const now = date ? new Date(date) : new Date();

      // Convert the date to Shanghai timezone
      const shanghaiTime = new Date(now.toLocaleString("en-US", { timeZone: "Asia/Shanghai" }));

      // Format the time with AM/PM indicator
      const hours = shanghaiTime.getHours();
      const minutes = shanghaiTime.getMinutes();
      const ampm = hours >= 12 ? "PM" : "AM";
      const formattedHours = hours % 12 || 12;
      const formattedTime = `${this.pad(formattedHours)}:${this.pad(minutes)} ${ampm}`;
      
      return formattedTime;
    },
    async setPreviousChatMsg() {
      // let res = await axios.get(
      //   `${api.customerServiceUrl}/sessions?customerid=${this.$route.query?.userData}`
      // );
      // let keys = res?.data?.aestoken;
      // if (keys) {
        // keys = JSON.parse(keys);
        let res = await axios.get(
          `${api.customerServiceUrl}/recordinformation?customerid=${this.$route.query?.userData}`
        );
        const data = res?.data;
        for (let i = 0; i < data?.length; i++) {
          const channelId = data[i]?.channelId;
          const content = data[i]?.content;
          const chattime = data[i]?.chattime;
          const receive = data[i]?.receive;
          const type = data[i]?.type;
          const currentTime = this.formatTime(chattime);
          
          console.log(type)
          if (type === "image") {
          const defaultImage = '@/assets/default-image.jpg';
          // const res = await this.getImage(content);
          // const imgcontent = res?.data;
         this.selectedFile.push({ src: defaultImage, index: i });
         this.downloadFile.push({content: content, index: i})
         var downloadUrl = `${api.customerServiceUrl}/getimage?msid=${content}`;
        //  const messageId = Date.now();
            this.chats.push({
              id: content,
              currentTime,
              receive,
              // photos: [defaultImage],
              message: `图片加载中.....<br><br>
              <a href="${downloadUrl}" class="download-link" style="color: yellow; text-decoration: underline;">
              如果您的网络加载速度慢,请点此下载图片</a>`
            });

          
    //       const downloadUrl = `${api.customerServiceUrl}/getimage?msid=${content}`;
    //     const messageId = Date.now();
    // this.chats.push({
    //     id: messageId,
    //     currentTime: this.currentTime,
    //     receive: 0,
    //     message: `图片加载中.....<br><br>
    //           <a href="#" @click.prevent="openImage('${content}')" style="color: blue; text-decoration: underline;">
    //           如果您的网络加载速度慢,请点此下载图片</a>`
         
    //   });

    // try {
    //     const res = await this.getImage(content);
    //     image = res?.data;
    //     imgData.push(image);

    //     // Replace the loading message with the actual image
    //     const messageIndex = this.chats.findIndex(chat => chat.id === messageId);
    //     if (messageIndex !== -1) {
    //         this.chats[messageIndex] = {
    //             id: messageId,
    //             currentTime: this.currentTime,
    //             receive: 0,
    //             photos: [image],
    //         };
    //     }

    //     // inputText = null;
    // } catch (error) {
    //     console.error("Image fetching failed:", error);

    //     // Show an error message if fetching fails
    //     this.chats[this.chats.length - 1] = {
    //         currentTime: this.currentTime,
    //         receive: 0,
    //         photos: ["图片加载失败，请稍后重试。"],
    //     };
    // }
          } else {
            // const bytes = CryptoJS.AES.decrypt(content, keys[channelId]);
            // if (bytes) {
            //   const decryptedData = bytes.toString(CryptoJS.enc.Utf8);
              this.chats.push({
                currentTime,
                receive,
                message: this.decompressedString(content),
              });
            // }
          }
        }
        this.downloadFile.forEach((fileObj) => {
      this.getImage(fileObj.content)
        .then((res) => {
          const imgcontent = res?.data; // Extract downloaded image
          // Find the chat object with matching id
          const messageIndex = this.chats.findIndex(chat => chat.id === fileObj.content);
          
          if (messageIndex !== -1) {
            var re = this.chats[messageIndex].receive
            var c = this.chats[messageIndex].currentTime
            this.chats[messageIndex] = {
                id: fileObj.content,
                currentTime: c,
                receive: re,
                photos: [imgcontent],
            };
        } else {
            console.warn(`Chat with id ${fileObj.content} not found`);
          }
          const sf = this.selectedFile.find(sf => sf.index == fileObj.index)
          if(sf){
            sf.src = imgcontent
          }
        })
        .catch((error) => {
          console.error(`Error downloading image for ${fileObj.content}:`, error);
        });
    });
      // }
    },
    onSelectEmoji(emoji) {
      console.log(emoji);
      this.text += emoji.i;
    },
    async onChangeMessage() {
      let payload = {
        uid: this.each,
        // touid: this.username,
        touid: this.$route.query?.userData,
        content: "test",
        receive: 1,
        type: "istyping",
        chattime: this.currentTime.toString(),
      };
      if (this.text.length > 5 && !this.isTyping) {
        this.isTyping = true;
        payload.content = this.compressString("test");
        payload.type = "istyping";
        await this.sendMessage(payload);
      } else if (this.text.length < 1 && this.isTyping) {
        this.isTyping = false;
        payload.content = this.compressString("test");
        payload.type = "notyping";
        await this.sendMessage(payload);
      }
    },
    showImg(chatIndex) {
      const tmpIndex = this.selectedFile.findIndex((data) => data.index === chatIndex);
      if (tmpIndex >= 0) {
        this.indexRef = tmpIndex;
        this.visibleRef = true;
      }
    },
    onHide() {
      this.visibleRef = false;
    },
    startConnect() {
      console.log("-------each", this.each);
      this.channel = this.channel + this.each; //chat + generateduuid is the channel
      // this.channel = "hl9999chat:" + this.each; //chat + generateduuid is the channel myanmar

      // Use WebSocket transport endpoint

      this.centrifuge = new Centrifuge(api.customerServiceSocketUrl, {
        data: {
          "user-agent": "Chrome",
          jointype: "client",
          userid: this.channel,
          // phonenumber: this.username,
          // username: this.username || "",
          // realname: this.realname || "",
          ip: this.ipa,
          data: this.$route.query?.userData
        },
      });

      this.centrifuge.on("connecting", function (ctx) {
        console.log("connecting " + JSON.stringify(ctx));
      });

      this.centrifuge.on("disconnected", function (ctx) {
        console.log("Disconnected");
      });

      // bind listeners on centrifuge object instance events.
      this.centrifuge.on("connected", (ctx) => {
        console.log("connected channel" + JSON.stringify(ctx));
        // this.getkeyaes();
      });

      this.centrifuge.on("message", function (ctx) {
        console.log("Message received");
      });

      this.centrifuge.on("publication", function (ctx) {
        console.log("📟 Server-side publication from channel ", JSON.stringify(ctx.data));
      });

      this.centrifuge.on("join", function (ctx) {
        console.log("➡️ Server-side join from channel ");
      });

      this.centrifuge.on("leave", function (ctx) {
        console.log("⬅️ Server-side leave from channel ", JSON.stringify(ctx.info));
      });

      this.centrifuge.on("subscribing", function (ctx) {
        console.log("🚧 Subscribing on server-side channel ");
      });

      this.centrifuge.on("unsubscribed", function (ctx) {
        console.log("⭕ Unsubscribed from server-side channel ");
      });

      this.centrifuge.on("subscribed", function (ctx) {
        console.log("✅ Subscribed to server-side channel ");
      });

      // Allocate Subscription to a channel.
      this.sub = this.centrifuge.newSubscription(this.channel);

      // React on `news` channel real-time publications.
      // this.sub.on('publication', function(ctx) {
      //     this.tmp = ctx.data.content;
      //     console.log(tmp);
      // });

      //this.sub.on('publication', handlePublication);
      this.sub.on("publication", handlePublication.bind(this));

      // Trigger subscribe process.
      this.sub.subscribe();

      // Trigger actual connection establishement.
      this.centrifuge.connect();

      async function handlePublication(ctx) {
        let parseData = ctx.data;
        // let parseData = this.parseMessage(data);
        this.operatorName = parseData?.uid;
        let inputText = parseData.content;
        console.log("Received data:", parseData);
        const inputType = parseData.type;
        let image = null;
        const imgData = [];

        // let parseMsg = this.parseMessage(inputText);
        this.currentTime = this.formatTime();
        this.showTime = this.formatShowTime();
        const isBottom = this.checkIsBottom();

        if (inputType == "image") {
        
        //   const res = await this.getImage(inputText);
        //   image = res?.data;
        //   // const parseData = this.parseMessage(image);
        //   imgData.push(image);
        //   inputText = null;
        //   this.chats.push({
        //     currentTime: this.currentTime,
        //     receive: 0,
        //     photos: [image],
        //   });
        // -------------------------testing-----------------------------

        const downloadUrl = `${api.customerServiceUrl}/getimage?msid=${inputText}`;
        const messageId = Date.now();
    this.chats.push({
        id: messageId,
        currentTime: this.showTime,
        receive: 0,
        message: `图片加载中.....<br><br>
              <a href="${downloadUrl}" class="download-link" style="color: yellow; text-decoration: underline;">
              如果您的网络加载速度慢,请点此下载图片</a>`    
        // message: `图片加载中.....`
      });

    try {
        const res = await this.getImage(inputText);
        image = res?.data;
        imgData.push(image);

        // Replace the loading message with the actual image
        const messageIndex = this.chats.findIndex(chat => chat.id === messageId);
        if (messageIndex !== -1) {
            this.chats[messageIndex] = {
                id: messageId,
                currentTime: this.showTime,
                receive: 0,
                photos: [image],
            };
        }

        inputText = null;
    } catch (error) {
        console.error("Image fetching failed:", error);

        // Show an error message if fetching fails
        this.chats[this.chats.length - 1] = {
            currentTime: this.currentTime,
            receive: 0,
            photos: ["图片加载失败，请稍后重试。"],
        };
    }
    // --------------------------testing end ------------------------------
          this.adminIsTyping = false;
          this.selectedFile.push({ src: image, index: this.chats.length - 1 });

          if (isBottom) {
            setTimeout(() => {
              this.liveChatScrollTop();
            }, 1000);
          } else {
            this.newMsgFlg = true;
          }
        } else if (inputType === "message") {
          // var detext = await this.decryptData(inputText);
          inputText = this.decompressedString(inputText);
          // inputText = this.decryptData(inputText);
          console.log(inputText)
          this.chats.push({
            currentTime: this.showTime,
            receive: 0,
            message: inputText,
          });
          this.adminIsTyping = false;

          if (isBottom) {
            setTimeout(() => {
              this.liveChatScrollTop();
            }, 1000);
          } else {
            this.newMsgFlg = true;
          }
        } else if (inputType === "istyping") {
          this.adminIsTyping = true;
        } else if (inputType === "notyping") {
          this.adminIsTyping = false;
        }else if(inputType === "kickout"){
          // window.parent.location.href  = "https://www.google.com"
        }

        return inputText;
      }
    },
    async handleImageDownload(event) {
      console.log("clicking")
        const link = event.target.closest(".download-link");

        if (link) {
            event.preventDefault();  // Prevent the default behavior of opening the link

            const url = link.getAttribute("href");
            console.log(url)
            try {
                const res = await axios.get(url);
                const imageUrl = res?.data;  // The base64 string from your backend
                // const imageUrl = `data:image/jpeg;base64,${base64Image}`;  // Or 'image/png' if needed

                // Open the image in a new tab
                const tempLink = document.createElement("a");
                tempLink.href = imageUrl;
                tempLink.download = "image.jpg";  // Specify the filename for download
                tempLink.click();
            } catch (error) {
                console.error("Error fetching image:", error);
                alert("图片加载失败，请稍后重试。");
            }
        }
    },
    
    liveChatScrollTop() {
      const container = this.$refs.liveChatScrollContainer;
      if (container) {
        const scrollHeight = container.scrollHeight; // Total height of the content
        const clientHeight = container.clientHeight; // Visible height of the container
        container.scrollTo({ top: scrollHeight + 10, behavior: "smooth" });
      }
      this.newMsgFlg = false;
    },
    checkIsBottom() {
      let isAtBottom = false;
      const container = this.$refs.liveChatScrollContainer;
      if (container) {
        const scrollHeight = container.scrollHeight; // Total height of the content
        const clientHeight = container.clientHeight; // Visible height of the container
        const scrollTop = container.scrollTop; // Current scroll position from the top
        // Check if the scroll position is at or within 50px of the bottom
        isAtBottom = scrollTop + clientHeight >= scrollHeight;
      }
      return isAtBottom;
    },
    compressString(str) {
      const strBytes = new TextEncoder().encode(str);
      const compressed = pako.gzip(strBytes);
      const base64Encoded = String.fromCharCode.apply(null, compressed);
      return btoa(base64Encoded);
    },
    decompressedString(compressedString) {
      if (compressedString === "") {
        alert("请先压缩一些文本或输入有效的压缩字符串！");
        return;
      }
      const strData = atob(compressedString);
      const charData = strData.split("").map((x) => x.charCodeAt(0));
      const binData = new Uint8Array(charData);
      const decompressed = pako.ungzip(binData);
      const decompressedString = new TextDecoder().decode(decompressed);
      return decompressedString;
    },
    openFileInput() {
      this.$refs.fileInput.click();
    },
    openEmojiIcon() {
      this.showEmojiDialog = !this.showEmojiDialog;
    },
    handleFileUpload() {
      // Access the file(s) selected by the user
      const files = this.$refs.fileInput.files;

      if (files) {
        for (let i = 0; i < files.length; i++) {
          const file = files[i];
          const reader = new FileReader();
          reader.readAsDataURL(file);
          reader.onload = (e) => {
            const img = new Image();
            img.src = reader.result;
            this.originalImages.push(reader.result);
            img.onload = () => {
              const canvas = document.createElement("canvas");
              const maxWidth = 1200; // Example maximum width
              const maxHeight = 900; // Example maximum height

              let targetWidth = img.width;
              let targetHeight = img.height;

        // Maintain aspect ratio
            if (img.width > maxWidth || img.height > maxHeight) {
              const widthRatio = maxWidth / img.width;
              const heightRatio = maxHeight / img.height;
              const scaleRatio = Math.min(widthRatio, heightRatio);

              targetWidth = img.width * scaleRatio;
              targetHeight = img.height * scaleRatio;
            }
              canvas.width = targetWidth;
              canvas.height = targetHeight;
              // var maxWidth = 800; // Define the maximum width of the image
							// var maxHeight = 600; // Define the maximum height of the image
							// var width = img.width;
							// var height = img.height;
							// if (width > height) {
							//     if (width > maxWidth) {
							//       height *= maxWidth / width;
							//       width = maxWidth;
							//     }
							//   } else {
							//     if (height > maxHeight) {
							//       width *= maxHeight / height;
							//       height = maxHeight;
							//     }
							//   }
							
							//   // Set the canvas dimensions to the new dimensions
							// canvas.width = width;
							// canvas.height = height;
              // canvas.width = img.width;
              // canvas.height = img.height;
              const ctx = canvas.getContext("2d");
              ctx.imageSmoothingEnabled = true;
              ctx.imageSmoothingQuality = 'high';
              ctx.drawImage(img, 0, 0, targetWidth, targetHeight);

              const webpQuality = 0.7; // Adjust this value between 0 and 1 as needed
              const webpDataUrl = canvas.toDataURL("image/webp", webpQuality);
              this.images.push(webpDataUrl);
            };
            img.src = e.target.result;
          };
        }
      }
    },
    startsWithSpaceThenCharacter(text) {
      const regex = /^\s*$/;
      return regex.test(text);
    },
    async send() {
      console.log("username")
      console.log(this.username)
      if (this.isDisabledSendBtn) {
        this.$toast.error("请稍候。上一条消息无法发送完毕。", {
          position: "bottom",
          duration: 3000,
        });
        return;
      }
      this.isDisabledSendBtn = true;
      this.message = this.text;
      this.currentTime = this.formatTime();
      this.showTime = this.formatShowTime();
      const payload = {
        uid: this.each,
        // touid: this.username,
        touid: this.$route.query?.userData,
        content: null,
        receive: 1,
        type: "message",
        chattime: this.currentTime.toString(),
      };
      let res = {};
      if (this.originalImages.length > 0) {
        console.log("image length")
        console.log(this.originalImages.length)
        // payload.touid = 0;
        for (let i = 0; i < this.originalImages.length; i++) {
          // payload.content = this.compressString(this.originalImages[i]);
          payload.type = "image";
          payload.content = this.originalImages[i];
          res = await this.saveImage(payload);
          if (res?.data?.messageid) {
            this.chats.push({
              currentTime: this.showTime,
              receive: 1,
              photos: [this.originalImages[i]],
            });
            this.selectedFile.push({ src: this.originalImages[i], index: this.chats.length - 1 });
            const messageId = res.data.messageid;
            payload.content = messageId?.toString();
            res = await this.sendMessage(payload);
          }
        }
        this.originalImages =[]
      }

      if (this.message && !this.startsWithSpaceThenCharacter(this.message)) {
        // payload.content = await this.encryptData(this.compressString(this.message));
        payload.content = this.compressString(this.message);
        res = await this.sendMessage(payload);
        this.chats.push({
          currentTime: this.showTime,
          receive: 1,
          message: this.message,
        });
      }

      this.message = "";
      this.images = [];
      this.text = "";
      this.showEmojiDialog = false;
      this.liveChatScrollTop();
      this.isDisabledSendBtn = false;
      this.isTyping = false;
    },
    parseMessage(buffer) {
      const Root = protobuf.parse(this.protoJson).root;
      const MyMessage = Root.lookupType("entity.ChatDTOProto");

      // Decode the buffer into a JavaScript object
      const decodedMessage = MyMessage.decode(buffer);
      return MyMessage.toObject(decodedMessage);
    },
    // Serialize Protocol Buffer message
    serializeMessage(data) {
      const Root = protobuf.parse(this.protoJson).root;
      // const Root = protobuf.Root.fromJSON();
      const MyMessage = Root.lookupType("entity.ChatDTOProto");

      // Create a new message from the provided data
      const message = MyMessage.create(data);

      // Encode the message to a buffer
      const buffer = MyMessage.encode(message).finish();

      const bufferArr = Object.values(buffer);

      return bufferArr;
    },
    async saveImage(payload) {
      const res = await axios.post(api.customerServiceUrl + "/savemessage", payload);
      return res;
    },
    async getImage(msgId) {
      const res = await axios.get(`${api.customerServiceUrl}/getimage?msid=${msgId}`);
      return res;
    },
    async getWelcomeMsg() {
      let channelParam = this.$route.query["channel"] || "";
      channelParam = (channelParam === "hl9999" || channelParam === "stock" || channelParam === "sso" || channelParam === "betxso") ? this.$route.query["channel"] + "chat" : "chat";
      const res = await axios.get(`${api.customerServiceUrl}/welcome?channel=${channelParam}`);
      return res;
    },
    async sendMessage(msg = null) {
      const headers = {
        "Content-Type": "multipart/form-data",
      };
      if (msg?.type !== "istyping" && msg?.type !== "notyping") {
        headers.token = this.each;
      }
      const probufData = this.serializeMessage(msg);
      const payload = JSON.stringify({ json: msg, socket: msg });

      await fetch(api.customerSendMessageUrl, {
        method: "POST",
        headers: headers,
        body: payload,
      })
        .then((response) => {
          console.log("---------response", response);
        })
        .catch((error) => {
          if (error.response) {
            console.log("Error data:", error.response?.data);
            console.log("Error status:", error.response?.status);
            console.log("Error headers:", error.response?.headers);
          } else if (error.request) {
            console.log("No response received:", error?.request);
          } else {
            console.log("Error message:", error?.message);
          }
        });

      // await axios.post(api.customerSendMessageUrl, payload, { headers });
      // const parseMessage = this.parseMessage(probufData);
      // await this.sub.publish({ json: msg, proto: probufData });
    },
    async handleService(service) {
      this.message = service;
      this.currentTime = this.formatTime();
      this.showTime = this.formatShowTime();
      const payload = {
        uid: this.each,
        // touid: this.username,
        touid: this.$route.query?.userData,
        content: null,
        receive: 1,
        type: "message",
        chattime: this.currentTime.toString(),
      };

      // payload.content = await this.encryptData(this.compressString(this.message));
      payload.content = this.compressString(this.message);
      await this.sendMessage(payload);
      this.chats.push({
        currentTime: this.showTime,
        receive: 1,
        message: this.message,
      });

      this.message = "";
      this.text = "";
      this.liveChatScrollTop();
      this.isDisabledSendBtn = false;
      this.isTyping = false;
      this.showEmojiDialog = false;
    },
    pad(num) {
      return num < 10 ? "0" + num : num;
    },
    handleFileInputChange(event) {
      const file = event.target.files[0];
      if (file) {
        this.convertToWebP(file);
      }
    },
    async convertToWebP(file) {
      const reader = new FileReader();
      reader.readAsDataURL(file);
      reader.onload = async () => {
        const img = new Image();
        img.src = reader.result;

        img.onload = async () => {
          const canvas = document.createElement("canvas");

          const maxWidth = 1200; // Example maximum width
              const maxHeight = 900; // Example maximum height

              let targetWidth = img.width;
              let targetHeight = img.height;

        // Maintain aspect ratio
            if (img.width > maxWidth || img.height > maxHeight) {
              const widthRatio = maxWidth / img.width;
              const heightRatio = maxHeight / img.height;
              const scaleRatio = Math.min(widthRatio, heightRatio);

              targetWidth = img.width * scaleRatio;
              targetHeight = img.height * scaleRatio;
            }
          canvas.width = targetWidth;
          canvas.height = targetHeight;
          // canvas.width = img.width;
          // canvas.height = img.height;



          const ctx = canvas.getContext("2d");
          ctx.imageSmoothingEnabled = true;
          ctx.imageSmoothingQuality = 'high';
          ctx.drawImage(img, 0, 0, targetWidth, targetHeight);

          const webpQuality = 0.7; // Adjust this value between 0 and 1 as needed
          const webpDataUrl = canvas.toDataURL("image/webp", webpQuality);

          // const webpDataUrl = canvas.toDataURL("image/webp");
          this.imageDataUrl = webpDataUrl;
        };
      };
    },
    setupPasteHandler() {
      document.addEventListener("paste", this.handlePaste);
    },
    handlePaste(event) {
      const items = (event.clipboardData || event.originalEvent.clipboardData).items;
      for (const item of items) {
        if (item.type.indexOf("image") === 0) {
          const blob = item.getAsFile();
          const reader = new FileReader();
          reader.readAsDataURL(blob);
          reader.onload = (e) => {
            const img = new Image();
            img.onload = () => {
              const canvas = document.createElement("canvas");

              const maxWidth = 1200; // Example maximum width
              const maxHeight = 900; // Example maximum height

              let targetWidth = img.width;
              let targetHeight = img.height;

        // Maintain aspect ratio
            if (img.width > maxWidth || img.height > maxHeight) {
              const widthRatio = maxWidth / img.width;
              const heightRatio = maxHeight / img.height;
              const scaleRatio = Math.min(widthRatio, heightRatio);

              targetWidth = img.width * scaleRatio;
              targetHeight = img.height * scaleRatio;
            }
              canvas.width = targetWidth;
              canvas.height = targetHeight;

              // canvas.width = img.width;
              // canvas.height = img.height;
              const ctx = canvas.getContext("2d");
              ctx.imageSmoothingEnabled = true;
              ctx.imageSmoothingQuality = 'high';
              ctx.drawImage(img, 0, 0, targetWidth, targetHeight);
              
              const webpQuality = 0.7; // Adjust this value between 0 and 1 as needed
              const webpDataUrl = canvas.toDataURL("image/webp", webpQuality);

              // const webpDataUrl = canvas.toDataURL("image/webp");
              this.images.push(webpDataUrl);
              // this.images.push(e.target.result);
            };
            img.src = e.target.result;
          };
        }
      }
    },
    removeImage(index) {
      this.images.splice(index, 1);
    },
    collectImages() {
      const images = document.querySelectorAll(".dynamic-image");
      this.imageList = Array.from(images).map((img) => img.src);
    },
    showLightbox() {
      this.visible = true;
    },
    handleClose() {
      this.visible = false;
    },
    handleScroll() {
      const container = this.$refs.liveChatScrollContainer;
      const scrollHeight = container.scrollHeight;
      const clientHeight = container.clientHeight;
      const scrollTop = container.scrollTop;

      const isAtBottom = scrollTop + clientHeight >= scrollHeight;
      this.isAtTop = scrollTop === 0;

      if (isAtBottom) {
        this.newMsgFlg = false;
      }
    },
  },
  beforeDestroy() {
    document.removeEventListener("click", this.handleImageDownload);
    document.removeEventListener("paste", this.handlePaste);
    this.$refs.liveChatScrollContainer.removeEventListener("scroll", this.handleScroll);
  },
};
</script>

<style scoped  >
.typing-indicator-container {
  background: linear-gradient(#323232, #191919);
  border: 1px solid rgb(240, 240, 240);
  border-radius: 25px;
  font-size: 15px;
  word-break: break-word;
  color: white;
  max-width: calc(100% - 50%);
  display: inline;
  padding: 6px 14px;
  margin-left: 26px !important;
  position: fixed;
  height: 35px;
  bottom: 10vh;
}
.image-preview {
  margin-right: 4px;
  cursor: pointer;
}
.image-preview .preview {
  width: 100px; /* 预览图片大小 */
  height: 100px;
  margin-right: 10px;
  margin-top: 27px;
}
.tmp-images {
  display: flex;
  flex-wrap: wrap;
  margin-top: 10px;
  margin-left: 10px;
  position: fixed;
  bottom: 85px;
}
#weblivechatmain {
  height: 91.98vh;
  background-color: #fff;
  overflow-y: auto;
}

#weblivechatmain .weblivechat .weblivechatheader {
  display: flex;
  width: 100%;
  height: 8.5vh;
  position: fixed;
  color: #fff;
  background: linear-gradient(#323232, #191919);
  padding-top: 10px;
  padding-left: 31px;
  z-index: 9999;
}

#weblivechatmain .weblivechat .weblivechatheader .lefttext {
  margin-left: 10px;
  margin-top: 10px;
}

#weblivechatmain .weblivechat .weblivechatheader img {
  width: 5.5vh;
  height: 5.5vh;
  object-fit: cover;
}

#weblivechatmain .weblivechat .livebodymain {
  overflow: hidden;
  top: 1vh;
  position: relative;
  background-color: #fff;
}

#weblivechatmain .weblivechat .livebodymain .boxone {
  display: inline-block;
  width: 100%;
  margin: 20px 10px;
}

#weblivechatmain .weblivechat .livebodymain .boxone img {
  width: 100px;
  height: 100px;
  object-fit: cover;
  margin-left: 20px;
}

#weblivechatmain .weblivechat .livebodymain .boxone .boxonemessage {
  margin-left: 20px;
}

#weblivechatmain .weblivechat .livebodymain .boxone .time {
  color: rgb(178, 178, 178);
  font-size: 12px;
  vertical-align: top;
}

#weblivechatmain .weblivechat .livebodymain .boxone .welcometext {
  background: linear-gradient(#323232, #191919);
  border: 1px solid rgb(240, 240, 240);
  padding: 10px 15px;
  border-radius: 3px;
  font-size: 15px;
  word-break: break-word;
  color: white;
  max-width: calc(100% - 50%);
  display: inline-block;
}

#weblivechatmain .web-service-content {
  padding-left: 14px;
  display: flex;
  flex-wrap: wrap;
  margin-left: 20px;
}

#weblivechatmain .web-service-class {
  background: linear-gradient(#323232, #191919);
  color: rgb(255, 255, 255);
  cursor: pointer;
  height: 32px;
  line-height: 32px;
  padding: 0px 16px;
  font-size: 14px;
  box-sizing: border-box;
  display: inline-block;
  border-radius: 15px;
  margin-right: 8px;
  margin-bottom: 8px;
}

#weblivechatmain .web-right-message-body {
  padding-top: 10px;
  padding-bottom: 10px;
  padding-left: 10px;
  display: flex;
  justify-content: right;
}

#weblivechatmain .web-right-message-area {
  float: right;
  text-align: right;
  max-width: calc(100% - 50%);
  margin-right: 30px;
}

#weblivechatmain .web-right-message-time {
  color: rgb(178, 178, 178);
  font-size: 12px;
  margin-bottom: 2px;
  position: relative;
}

#weblivechatmain .web-right-message-content {
  max-width: 100%;
  position: relative;
  background: linear-gradient(#323232, #191919);
  border-radius: 3px;
  border: 1px solid rgb(240, 240, 240);
  margin-left: 30px;
  float: right;
  color: white;
  white-space: normal;
  text-align: left;
  padding: 10px 15px;
  font-size: 15px;
}

#weblivechatmain .new-msg {
  position: fixed;
  bottom: 8vh;
  padding: 10px 16px;
  background: #655c5c;
  color: #fff;
  border-top: 1px solid rgb(237, 237, 237);
  margin-left: 40%;
  cursor: pointer;
}

#weblivechatmain .emoji-container {
  position: fixed;
  bottom: 73px;
  right: 10px;
  background: #ffffff;
  padding: 7px;
}

#weblivechatmain .web-livechat-footer {
  width: 100%;
  display: flex;
  height: 8vh;
  position: fixed;
  bottom: 0;
  padding: 7px 5px;
  background: #ffffff;
  border-top: 1px solid rgb(237, 237, 237);
  align-items: center;
  padding: 7px;
}

#weblivechatmain .emoji-btn-icon {
  width: 25px;
  padding: 6px;
  font-size: 20px;
  cursor: pointer;
}

#weblivechatmain .upload-icon {
  width: 25px;
  padding: 6px;
  font-size: 20px;
  cursor: pointer;
}

#weblivechatmain .text-input {
  flex: 1 1 auto;
  width: 100px;
  display: inline-grid;
  height: 5vh;
}

#weblivechatmain .text-input input {
  background: rgb(243, 244, 248);
  border: none;
  padding: 0px 10px;
}

#weblivechatmain .text-input input:focus-visible {
  outline: none;
}

#weblivechatmain .send-btn {
  flex: 0 0 70px;
  width: 70px;
  margin-left: 6px;
  width: auto;
  height: auto;
  display: inline-block;
  vertical-align: middle;
  font-size: 14px;
  border: 0px;
  outline: none;
  border-radius: 3px;
  cursor: pointer;
  text-align: center;
  text-decoration: none;
  opacity: 1;
  color: white;
  background: linear-gradient(#323232, #191919);
  height: 5vh;
  line-height: 5vh;
}

/*#weblivechatmain {
  height: 91.98vh;
  background-color: #fff;
  overflow-y: auto;
  .weblivechat {
    .weblivechatheader {
      display: flex;
      width: 100%;
      height: 8.5vh;
      position: fixed;
      color: #fff;
      background: linear-gradient(#323232, #191919);
      padding-top: 10px;
      padding-left: 31px;
      z-index: 9999;

      .lefttext {
        margin-left: 10px;
        margin-top: 10px;
      }
      img {
        width: 5.5vh;
        height: 5.5vh;
        object-fit: cover;
      }
    }

    .livebodymain {
      // height: 1000px;
      overflow: hidden;
      top: 1vh;
      position: relative;
      background-color: #fff;
      // padding-bottom: 8vh;
      // height: 135vh;

      .boxone {
        display: inline-block;
        width: 100%;
        margin: 20px 10px;

        img {
          width: 100px;
          height: 100px;
          object-fit: cover;
          margin-left: 20px;
        }
        .boxonemessage {
          margin-left: 20px;
        }
        .time {
          color: rgb(178, 178, 178);
          font-size: 12px;
          vertical-align: top;
        }
        .welcometext {
          background: linear-gradient(#323232, #191919);
          border: 1px solid rgb(240, 240, 240);
          padding: 10px 15px;
          border-radius: 3px;
          font-size: 15px;
          word-break: break-word;
          color: white;
          max-width: calc(100% - 50%);
          display: inline-block;
        }
      }
    }
  }

  .web-service-content {
    padding-left: 14px;
    display: flex;
    flex-wrap: wrap;
    margin-left: 20px;
  }
  .web-service-class {
    background: linear-gradient(#323232, #191919);
    color: rgb(255, 255, 255);
    cursor: pointer;
    height: 32px;
    line-height: 32px;
    padding: 0px 16px;
    font-size: 14px;
    box-sizing: border-box;
    display: inline-block;
    border-radius: 15px;
    margin-right: 8px;
    margin-bottom: 8px;
  }
  .web-right-message-body {
    padding-top: 10px;
    padding-bottom: 10px;
    padding-left: 10px;
    // display: inline-block;
    display: flex;
    justify-content: right;
  }
  .web-right-message-area {
    float: right;
    text-align: right;
    max-width: calc(100% - 50%);
    margin-right: 30px;
  }
  .web-right-message-time {
    color: rgb(178, 178, 178);
    font-size: 12px;
    margin-bottom: 2px;
    position: relative;
  }
  .web-right-message-content {
    max-width: 100%;
    position: relative;
    background: linear-gradient(#323232, #191919);
    border-radius: 3px;
    border: 1px solid rgb(240, 240, 240);
    margin-left: 30px;
    float: right;
    color: white;
    white-space: normal;
    text-align: left;
    padding: 10px 15px;
    font-size: 15px;
    // left: 47rem;
  }
  .new-msg {
    // height: 5vh;
    // width: 134px;
    position: fixed;
    bottom: 8vh;
    padding: 10px 16px;
    background: #655c5c;
    color: #fff;
    border-top: 1px solid rgb(237, 237, 237);
    margin-left: 40%;
    cursor: pointer;
  }
  .emoji-container {
    position: fixed;
    bottom: 73px;
    right: 10px;
    background: #ffffff;
    padding: 7px;
  }
  .web-livechat-footer {
    width: 100%;
    display: flex;
    height: 8vh;
    position: fixed;
    bottom: 0;
    padding: 7px 5px;
    background: #ffffff;
    border-top: 1px solid rgb(237, 237, 237);
    align-items: center;
    padding: 7px;
  }
  .emoji-btn-icon {
    width: 25px;
    padding: 6px;
    font-size: 20px;
    cursor: pointer;
  }
  .upload-icon {
    width: 25px;
    padding: 6px;
    font-size: 20px;
    cursor: pointer;
  }
  .text-input {
    flex: 1 1 auto;
    width: 100px;
    display: inline-grid;
    height: 5vh;
  }
  .text-input input {
    background: rgb(243, 244, 248);
    border: none;
    padding: 0px 10px;
  }
  .text-input input:focus-visible {
    outline: none;
  }
  .send-btn {
    flex: 0 0 70px;
    width: 70px;
    margin-left: 6px;
    width: auto;
    height: auto;
    display: inline-block;
    vertical-align: middle;
    font-size: 14px;
    border: 0px;
    outline: none;
    border-radius: 3px;
    cursor: pointer;
    text-align: center;
    text-decoration: none;
    opacity: 1;
    color: white;
    background: linear-gradient(#323232, #191919);
    height: 5vh;
    line-height: 5vh;
  }
}*/
.removeImage {
  position: relative;
  top: -44px;
  right: 11px;
  /* border: 1px solid #e3e3e3; */
  width: 18px;
}

.goback-bg {
  background-color: #282828 !important;
  top: 0;
  right: 0;
  left: 0;
  z-index: 50;
  position: sticky;
  height: 4vh !important;
}
.typingmain {
  position: absolute;
  bottom: 190px;
}
</style>
