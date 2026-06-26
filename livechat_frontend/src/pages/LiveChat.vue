<template>
  <div id="weblivechatmain" ref="liveChatScrollContainer">
    <div class="weblivechat">
      <div class="livebodymain">
        <div class="boxone">
          <div class="boxonemessage">
            <div>
              <span class="time">new_service </span>
            </div>
            <p class="welcometext" v-if="welcomeMsg">
              {{ welcomeMsg }}
            </p>
            <div
              v-else
              id="editor"
              class="col-sm-10"
              style="font-size: medium; padding: 0"
            ></div>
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

        <div
          v-for="(chat, chatIndex) in chats"
          :key="chat.id"
          :class="[chat.receive === 1 ? 'web-livechat-right' : 'boxone']"
        >
          <div :class="[chat.receive === 1 ? 'web-right-message-body' : '']">
            <div
              :class="[
                chat.receive === 1 ? 'web-right-message-area' : 'boxonemessage',
              ]"
            >
              <div v-if="chat.receive === 0">
                <span class="time">{{ operatorName }} {{ chat.currentTime }}</span>
              </div>
              <div v-if="chat.receive === 1">
                <span class="web-right-message-time">
                  {{ chat.currentTime }}
                  <!-- Message status indicators -->
                  <span v-if="chat.status === 'sending'" class="status-indicator sending">⏳</span>
                  <span v-else-if="chat.status === 'sent'" class="status-indicator sent">✓</span>
                  <span v-else-if="chat.status === 'delivered'" class="status-indicator delivered">✓✓</span>
                  <span v-else-if="chat.status === 'failed'" class="status-indicator failed">❌</span>
                </span>
              </div>
              
                <div v-if="chat.receive !== 1" class="message-avatar-container avatar-system" style="display:flex">
                <!-- System Icon - UPDATED to use a three-person group icon -->
                    <img 
                      class="avatar" 
                      alt="#" 
                      src="../assets/people.jpg" 
                      style="width:50px; height:50px; border-radius:50%;" 
                    />
                        <p
                            v-if="chat?.message"
                            :class="[
                              chat.receive === 1
                                ? 'web-right-message-content'
                                : 'welcometext',
                              chat.status === 'failed' ? 'message-failed' : ''
                            ]"
                          >            
                            {{ chat.message }}
                            <!-- Retry button for failed messages -->
                            <button 
                              v-if="chat.status === 'failed' && chat.receive === 1" 
                              @click="retryMessage(chat)" 
                              class="retry-btn"
                            >
                              重试
                            </button>
                        </p>
              </div>
                      <p
                            v-if="chat?.message && chat.receive === 1"
                            :class="[
                              chat.receive === 1
                                ? 'web-right-message-content'
                                : 'welcometext',
                              chat.status === 'failed' ? 'message-failed' : ''
                            ]"
                          >            
                            {{ chat.message }}
                            <!-- Retry button for failed messages -->
                            <button 
                              v-if="chat.status === 'failed' && chat.receive === 1" 
                              @click="retryMessage(chat)" 
                              class="retry-btn"
                            >
                              重试
                            </button>
                        </p>
              <div
                v-if="chat?.photos?.length > 0"
                v-for="(image, index) in chat.photos"
                :key="index"
                class="image-preview"
                :class="{ 'image-sending': chat.status === 'sending' }"
              >
                <img
                  :src="image"
                  alt="Preview"
                  class="preview"
                  @click="() => showImg(chatIndex)"
                />
                <!-- Image upload progress -->
                <div v-if="chat.status === 'sending' && chat.receive === 1" class="upload-progress">
                  <div class="progress-bar">
                    <div class="progress-fill" :style="{ width: chat.uploadProgress + '%' }"></div>
                  </div>
                </div>
                <!-- Retry button for failed images -->
                <button 
                  v-if="chat.status === 'failed' && chat.receive === 1" 
                  @click="retryMessage(chat)" 
                  class="retry-btn-image"
                >
                  重试
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Temporary images preview -->
        <div class="tmp-images">
          <div
            v-for="(image, index) in images"
            :key="index"
            class="image-preview"
          >
            <img :src="image" alt="Preview" class="preview" />
            <img
              src="../assets/images/livechat/close.webp"
              alt=""
              class="removeImage"
              @click="removeImage(index)"
            />
          </div>
          <canvas
            ref="canvas"
            width="800"
            height="600"
            style="display: none"
          ></canvas>
        </div>

        <div class="typing-indicator-container" v-if="adminIsTyping">
          <TypingIndicator />
        </div>
        <div style="height: 100px"></div>
      </div>
      
      <div v-if="newMsgFlg" class="new-msg" @click="liveChatScrollTop()">
        <i class="bi bi-arrow-down-square-fill"></i>
        {{ $t("message.newMessage") }}
      </div>
      
      <div class="emoji-container">
        <EmojiPicker v-show="showEmojiDialog" @select="onSelectEmoji" />
      </div>

      <div class="web-livechat-footer">
       <div style="display:flex ;gap:10px">
         <div class="emoji-btn-icon">
          <i class="bi bi-emoji-smile" @click="openEmojiIcon"></i>
        </div>
        <div class="upload-icon">
         
          <i class="bi bi-image" @click="openFileInput"></i>
          <input
            type="file"
            @change="handleFileUpload"
            ref="fileInput"
            multiple
            style="display: none"
          />
        </div>
       </div>
       <div style="display: flex;">

         <div class="text-input">
           <input
             v-model="text"
             :placeholder="$t('message.plzenter')"
             @input="onChangeMessage()"
             @keyup.enter="send()"
           />
         </div>
         
         <div class="send-btn" @click="send()">
           {{ $t("message.send") }}
         </div>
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
import chatBundle from "../../protos/chatmessage.bundle.json";

export default {
  components: { VueEasyLightbox, TypingIndicator, EmojiPicker },
  data() {
    return {
      ipa: '',
      originalImages: [],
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
                   message ChatDTOProto {
                       optional string touid = 1;
                       optional string content = 2;
                       optional int32 receive = 3;
                       optional string uid = 4;
                       optional string type = 5;
                       optional string chattime = 6;
                   }`,
      enckey: "5158635710824916",
      // New properties for instant messaging
      messageIdCounter: 0,
      pendingMessages: new Map(), // Track pending messages
      retryQueue: [], // Queue for retry attempts
      maxRetryAttempts: 3,
    };
  },
  
  async mounted() {
    const uuid = crypto.randomUUID();
    const paramObj = {
      phone: uuid,
      realname: uuid,
      username: uuid
    };

    const encryptedUserData = await this.encryptUserDataParam(paramObj);

    const expectedQueryDefaults = {
      userData: encryptedUserData,
      lang: '',
      url: 'mobile',
      ipa: ''
    };

    this.$route.query = {
      ...expectedQueryDefaults,
      ...this.$route.query
    };
    document.addEventListener("click", this.handleImageDownload);
    const quill = new Quill("#editor", {
      modules: {},
      readOnly: true,
    });
    this.each = crypto.randomUUID();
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
    this.fetchData();
    this.intervalId = setInterval(this.fetchData, 3000);
    const root = protobuf.Root.fromJSON(chatBundle);
    this.ChatMessage = root.lookupType("chat.v1.ChatMessage");
  },

  methods: {
    async encryptUserDataParam(paramObj) {
  const encoder = new TextEncoder();
  const key = new Uint8Array([
    1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16,
    17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32
  ]);
  const iv = new Uint8Array([1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16]);

  const cryptoKey = await crypto.subtle.importKey(
    'raw',
    key,
    { name: 'AES-CBC' },
    false,
    ['encrypt']
  );

  const data = encoder.encode(JSON.stringify(paramObj));  // <-- the data to encrypt
  const encrypted = await crypto.subtle.encrypt(
    { name: 'AES-CBC', iv },
    cryptoKey,
    data                                      // <-- 3rd arg required
  );

  return Array.from(new Uint8Array(encrypted))
    .map(b => b.toString(16).padStart(2, '0'))
    .join('');
},
    fetchData() {},
    
  async getip() {
      try {
    const res = await fetch(api.customerServiceFrontendUrlGateway + "/myip", {
      cache: "no-store",
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);

    const data = await res.json();
    this.ipa = data.ip;
  } catch (err) {
    console.error("Failed to get IP:", err);
    this.ipa = "";
  }
    },

    async getkeyaes() {
      console.log("-------this.each", this.each);
      const res = await axios.get(
        `${api.customerServiceFrontendUrl}/client/sessions?channelId=${this.each}`
      );
      this.aeskey = res?.data?.aestoken;
    },

    async encryptData(str) {
      if (!this.aeskey) {
        await this.getkeyaes();
      }
      if (this.aeskey) {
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
      } else {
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

    // Generate unique message ID
    generateMessageId() {
      return `msg_${Date.now()}_${++this.messageIdCounter}`;
    },

    // Add message instantly to UI (optimistic update)
    addMessageInstantly(messageData) {
      const messageId = this.generateMessageId();
      const message = {
        id: messageId,
        currentTime: this.formatShowTime(),
        receive: 1,
        status: 'sending',
        ...messageData
      };
      
      this.chats.push(message);
      this.pendingMessages.set(messageId, message);
      this.liveChatScrollTop();
      
      return messageId;
    },

    // Update message status
    updateMessageStatus(messageId, status, additionalData = {}) {
      const chatIndex = this.chats.findIndex(chat => chat.id === messageId);
      if (chatIndex !== -1) {
        this.chats[chatIndex] = {
          ...this.chats[chatIndex],
          status,
          ...additionalData
        };
      }
    },

    // Handle message send with instant display
    async sendMessageInstant(payload, messageData) {
      const messageId = this.addMessageInstantly(messageData);
      
      try {
        const res = await this.sendMessage(payload);
        
        // Update status to sent
        this.updateMessageStatus(messageId, 'sent');
        this.pendingMessages.delete(messageId);
        
        // Simulate delivery confirmation after a short delay
        setTimeout(() => {
          this.updateMessageStatus(messageId, 'delivered');
        }, 1000);
        
        return res;
      } catch (error) {
        console.error('Message send failed:', error);
        this.updateMessageStatus(messageId, 'failed');
        this.addToRetryQueue(messageId, payload, messageData);
        throw error;
      }
    },

    // Add failed message to retry queue
    addToRetryQueue(messageId, payload, messageData) {
      this.retryQueue.push({
        messageId,
        payload,
        messageData,
        attempts: 0
      });
    },

    // Retry failed message
    async retryMessage(chat) {
      const retryItem = this.retryQueue.find(item => item.messageId === chat.id);
      if (!retryItem || retryItem.attempts >= this.maxRetryAttempts) {
        this.$toast.error("重试次数已达上限", {
          position: "bottom",
          duration: 3000,
        });
        return;
      }

      retryItem.attempts++;
      this.updateMessageStatus(chat.id, 'sending');

      try {
        const res = await this.sendMessage(retryItem.payload);
        this.updateMessageStatus(chat.id, 'sent');
        
        setTimeout(() => {
          this.updateMessageStatus(chat.id, 'delivered');
        }, 1000);

        // Remove from retry queue
        const queueIndex = this.retryQueue.findIndex(item => item.messageId === chat.id);
        if (queueIndex !== -1) {
          this.retryQueue.splice(queueIndex, 1);
        }
      } catch (error) {
        console.error('Retry failed:', error);
        this.updateMessageStatus(chat.id, 'failed');
      }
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
        
        this.quillContent = res.data?.welcomemessage;
        if (res.data?.welcomemessage) {
          quill.setContents(JSON.parse(res.data?.welcomemessage));
        }

        if (res.data?.companyname) {
          this.companyName = "BetX集团客服";
        }
      }

      const index = this;
      Object.keys(this.$route.query).map(async (key) => {
        if (this.$route.query[key]) {
          if (key === "channel") {
            this.$route.query[key] === "hl9999" ||
            this.$route.query[key] === "stock" ||
            this.$route.query[key] === "sso"
              ? (index[key] = this.$route.query[key] + "chat:")
              : "chat:";
          } else if (key === "userData") {
            // Handle userData processing
          } else if (key === "query") {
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
        console.error("Failed to decode Base64 string:", error);
        return null;
      }
    },

    formatTime(date = null) {
      let now = new Date();
      if (date) {
        now = new Date(date);
      }
      const hours = now.getHours();
      const minutes = now.getMinutes();
      const ampm = hours >= 12 ? "PM" : "AM";
      const formattedHours = hours % 12 || 12;
      const formattedTime = `${this.pad(formattedHours)}:${this.pad(minutes)} ${ampm}`;
      return formattedTime;
    },

    formatShowTime(date = null) {
      const now = date ? new Date(date) : new Date();
      const shanghaiTime = new Date(
        now.toLocaleString("en-US", { timeZone: "Asia/Shanghai" })
      );
      const hours = shanghaiTime.getHours();
      const minutes = shanghaiTime.getMinutes();
      const ampm = hours >= 12 ? "PM" : "AM";
      const formattedHours = hours % 12 || 12;
      const formattedTime = `${this.pad(formattedHours)}:${this.pad(minutes)} ${ampm}`;
      return formattedTime;
    },

    async setPreviousChatMsg() {
      let res = await axios.get(
        `${api.customerServiceFrontendUrl}/recordinformation?customerid=${this.$route.query?.userData}`
      );
      const data = res?.data;
      for (let i = 0; i < data?.length; i++) {
        const channelId = data[i]?.channelId;
        const content = data[i]?.content;
        const chattime = data[i]?.chattime;
        const receive = data[i]?.receive;
        const type = data[i]?.type;
        const currentTime = this.formatTime(chattime);

        if (type === "image") {
          const messageId = this.generateMessageId();
          const defaultImage = "@/assets/default-image.jpg";
          this.selectedFile.push({ src: defaultImage, index: i });
          this.downloadFile.push({ content: content, index: i });
          var downloadUrl = `${api.customerServiceFrontendUrl}/getimage?msid=${content}`;
          
          this.chats.push({
            id: messageId,
            currentTime,
            receive,
            status: 'delivered',
            message: `图片加载中.....<br><br>
              <a href="${downloadUrl}" class="download-link" style="color: yellow; text-decoration: underline;">
              如果您的网络加载速度慢,请点此下载图片</a>`,
          });
        } else {
          const messageId = this.generateMessageId();
          this.chats.push({
            id: messageId,
            currentTime,
            receive,
            status: 'delivered',
            message: this.decompressedString(content),
          });
        }
      }
      
      // Load images asynchronously
      this.downloadFile.forEach((fileObj) => {
        this.getImage(fileObj.content)
          .then((res) => {
            const imgcontent = res?.data;
            const messageIndex = this.chats.findIndex(
              (chat) => chat.id === fileObj.content
            );

            if (messageIndex !== -1) {
              var re = this.chats[messageIndex].receive;
              var c = this.chats[messageIndex].currentTime;
              this.chats[messageIndex] = {
                ...this.chats[messageIndex],
                id: fileObj.content,
                currentTime: c,
                receive: re,
                photos: [imgcontent],
                status: 'delivered'
              };
            }
            
            const sf = this.selectedFile.find((sf) => sf.index == fileObj.index);
            if (sf) {
              sf.src = imgcontent;
            }
          })
          .catch((error) => {
            console.error(`Error downloading image for ${fileObj.content}:`, error);
          });
      });
    },

    onSelectEmoji(emoji) {
      console.log(emoji);
      this.text += emoji.i;
    },

    async onChangeMessage() {
      let payload = {
        uid: this.each,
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
      const tmpIndex = this.selectedFile.findIndex(
        (data) => data.index === chatIndex
      );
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
      this.channel = this.channel + this.each;

      this.centrifuge = new Centrifuge(api.customerServiceSocketUrl, {
        data: {
          "user-agent": "Chrome",
          jointype: "client",
          userid: this.channel,
          ip: this.ipa,
          data: this.$route.query?.userData,
        },
      });

      this.centrifuge.on("connecting", function (ctx) {
        console.log("connecting " + JSON.stringify(ctx));
      });

      this.centrifuge.on("disconnected", function (ctx) {
        console.log("Disconnected");
      });

      this.centrifuge.on("connected", (ctx) => {
        console.log("connected channel" + JSON.stringify(ctx));
      });

      this.centrifuge.on("message", function (ctx) {
        console.log("Message received");
      });

      this.centrifuge.on("publication", function (ctx) {
        console.log("📟 Server-side publication from channel ", JSON.stringify(ctx.data));
      });

      this.sub = this.centrifuge.newSubscription(this.channel);
      this.sub.on("publication", this.handlePublication.bind(this));
      this.sub.subscribe();
      this.centrifuge.connect();
    },

    async handlePublication(ctx) {
      let parseData = ctx.data;
      this.operatorName = parseData?.uid;
      let inputText = parseData.content;
      console.log("Received data:", parseData);
      const inputType = parseData.type;
      let image = null;
      
      this.currentTime = this.formatTime();
      this.showTime = this.formatShowTime();
      const isBottom = this.checkIsBottom();

      if (inputType == "image") {
        const messageId = this.generateMessageId();
        const downloadUrl = `${api.customerServiceFrontendUrl}/getimage?msid=${inputText}`;
        
        this.chats.push({
          id: messageId,
          currentTime: this.showTime,
          receive: 0,
          status: 'delivered',
          message: `图片加载中.....<br><br>
            <a href="${downloadUrl}" class="download-link" style="color: yellow; text-decoration: underline;">
            如果您的网络加载速度慢,请点此下载图片</a>`,
        });

        try {
          const res = await this.getImage(inputText);
          image = res?.data;

          const messageIndex = this.chats.findIndex(chat => chat.id === messageId);
          if (messageIndex !== -1) {
            this.chats[messageIndex] = {
              ...this.chats[messageIndex],
              photos: [image],
              message: null
            };
          }
        } catch (error) {
          console.error("Image fetching failed:", error);
          this.updateMessageStatus(messageId, 'failed', {
            message: "图片加载失败，请稍后重试。"
          });
        }

        this.adminIsTyping = false;
        this.selectedFile.push({ src: image, index: this.chats.length - 1 });

        if (isBottom) {
          setTimeout(() => {
            this.liveChatScrollTop();
          }, 100);
        } else {
          this.newMsgFlg = true;
        }
      } else if (inputType === "message") {
        inputText = this.decompressedString(inputText);
        const messageId = this.generateMessageId();
        
        this.chats.push({
          id: messageId,
          currentTime: this.showTime,
          receive: 0,
          status: 'delivered',
          message: inputText,
        });
        
        this.adminIsTyping = false;

        if (isBottom) {
          setTimeout(() => {
            this.liveChatScrollTop();
          }, 100);
        } else {
          this.newMsgFlg = true;
        }
      } else if (inputType === "istyping") {
        this.adminIsTyping = true;
      } else if (inputType === "notyping") {
        this.adminIsTyping = false;
      }

      return inputText;
    },

    async handleImageDownload(event) {
      const link = event.target.closest(".download-link");
      if (link) {
        event.preventDefault();
        const url = link.getAttribute("href");
        try {
          const res = await axios.get(url);
          const imageUrl = res?.data;
          const tempLink = document.createElement("a");
          tempLink.href = imageUrl;
          tempLink.download = "image.jpg";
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
        const scrollHeight = container.scrollHeight;
        container.scrollTo({ top: scrollHeight + 10, behavior: "smooth" });
      }
      this.newMsgFlg = false;
    },

    checkIsBottom() {
      let isAtBottom = false;
      const container = this.$refs.liveChatScrollContainer;
      if (container) {
        const scrollHeight = container.scrollHeight;
        const clientHeight = container.clientHeight;
        const scrollTop = container.scrollTop;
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
        return "";
      }
      try {
        const strData = atob(compressedString);
        const charData = strData.split("").map((x) => x.charCodeAt(0));
        const binData = new Uint8Array(charData);
        const decompressed = pako.ungzip(binData);
        const decompressedString = new TextDecoder().decode(decompressed);
        return decompressedString;
      } catch (error) {
        console.error("Decompression failed:", error);
        return compressedString;
      }
    },

    openFileInput() {
      this.$refs.fileInput.click();
    },

    openEmojiIcon() {
      this.showEmojiDialog = !this.showEmojiDialog;
    },

    handleFileUpload() {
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
              const maxWidth = 1200;
              const maxHeight = 900;

              let targetWidth = img.width;
              let targetHeight = img.height;

              if (img.width > maxWidth || img.height > maxHeight) {
                const widthRatio = maxWidth / img.width;
                const heightRatio = maxHeight / img.height;
                const scaleRatio = Math.min(widthRatio, heightRatio);

                targetWidth = img.width * scaleRatio;
                targetHeight = img.height * scaleRatio;
              }
              
              canvas.width = targetWidth;
              canvas.height = targetHeight;
              const ctx = canvas.getContext("2d");
              ctx.imageSmoothingEnabled = true;
              ctx.imageSmoothingQuality = "high";
              ctx.drawImage(img, 0, 0, targetWidth, targetHeight);

              const webpQuality = 0.7;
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

    serializeMessageProto(msg) {
      const payload = JSON.stringify(msg);
      const payloadsocket = JSON.stringify(msg);

      const err = this.ChatMessage.verify({ payload, payloadsocket });
      if (err) throw Error(err);

      const m = this.ChatMessage.create({ payload, payloadsocket });
      return this.ChatMessage.encode(m).finish();
    },

    // MAIN SEND FUNCTION - INSTANT MESSAGE DISPLAY (TELEGRAM-LIKE)
    async send() {
      if (!this.text.trim() && this.images.length === 0) {
        return;
      }

      // Store current message data
      const messageText = this.text.trim();
      const messageImages = [...this.images];
      
      // CLEAR INPUT IMMEDIATELY - This is the key fix!
      this.text = "";
      this.images = [];
      this.showEmojiDialog = false;
      
      this.currentTime = this.formatTime();
      this.showTime = this.formatShowTime();

      const basePayload = {
        uid: this.each,
        touid: this.$route.query?.userData,
        content: null,
        receive: 1,
        type: "message",
        chattime: this.currentTime.toString(),
      };

      // Handle text message with instant display
      if (messageText && !this.startsWithSpaceThenCharacter(messageText)) {
        const textPayload = {
          ...basePayload,
          content: this.compressString(messageText)
        };

        // Show message instantly
        this.sendMessageInstant(textPayload, {
          message: messageText
        });
      }

      // Handle images with instant display
      if (messageImages.length > 0) {
        for (let i = 0; i < messageImages.length; i++) {
          const imagePayload = {
            ...basePayload,
            type: "image",
            content: messageImages[i]
          };

          // Show image instantly
          const messageId = this.addMessageInstantly({
            photos: [messageImages[i]],
            uploadProgress: 0
          });

          // Simulate upload progress
          this.simulateUploadProgress(messageId);

          // Send image in background
          this.sendImageInBackground(messageId, imagePayload, messageImages[i]);
        }
      }

      // Stop typing indicator
      if (this.isTyping) {
        this.isTyping = false;
        const typingPayload = {
          ...basePayload,
          content: this.compressString("test"),
          type: "notyping"
        };
        this.sendMessage(typingPayload).catch(console.error);
      }
    },

    // Send image in background without blocking UI
    async sendImageInBackground(messageId, imagePayload, imageData) {
      try {
        const res = await this.saveImage(imagePayload);
        if (res?.data?.messageid) {
          this.selectedFile.push({
            src: imageData,
            index: this.chats.length - 1,
          });
          
          const finalPayload = {
            ...imagePayload,
            content: res.data.messageid?.toString()
          };
          
          await this.sendMessage(finalPayload);
          this.updateMessageStatus(messageId, 'sent');
          
          setTimeout(() => {
            this.updateMessageStatus(messageId, 'delivered');
          }, 1000);
        }
      } catch (error) {
        console.error('Image send failed:', error);
        this.updateMessageStatus(messageId, 'failed');
        this.addToRetryQueue(messageId, imagePayload, { photos: [imageData] });
      }
    },

    // Simulate upload progress for images
    simulateUploadProgress(messageId) {
      let progress = 0;
      const interval = setInterval(() => {
        progress += Math.random() * 15 + 5;
        if (progress >= 100) {
          progress = 100;
          clearInterval(interval);
        }
        this.updateMessageStatus(messageId, 'sending', { uploadProgress: progress });
      }, 200);
    },

    parseMessage(buffer) {
      const Root = protobuf.parse(this.protoJson).root;
      const MyMessage = Root.lookupType("entity.ChatDTOProto");
      const decodedMessage = MyMessage.decode(buffer);
      return MyMessage.toObject(decodedMessage);
    },

    serializeMessage(data) {
      const Root = protobuf.parse(this.protoJson).root;
      const MyMessage = Root.lookupType("entity.ChatDTOProto");
      const message = MyMessage.create(data);
      const buffer = MyMessage.encode(message).finish();
      const bufferArr = Object.values(buffer);
      return bufferArr;
    },

    async saveImage(payload) {
      const res = await axios.post(api.customerServiceFrontendUrl + "/savemessage", payload);
      return res;
    },



    async getImage(msgId) {
      const res = await axios.get(`${api.customerServiceFrontendUrl}/getimage?msid=${msgId}`);
      return res;
    },

    async getWelcomeMsg() {
      let channelParam = this.$route.query["channel"] || "";
      channelParam =
        channelParam === "hl9999" ||
        channelParam === "stock" ||
        channelParam === "sso" ||
        channelParam === "betxso"
          ? this.$route.query["channel"] + "chat"
          : "chat";
      const res = await axios.get(
        `${api.customerServiceFrontendUrl}/welcome?channel=${channelParam}`
      );
      return res;
    },

    async sendMessage(msg = null) {
      console.log("---------sendMessage", msg);
      const headers = {
        "Content-Type": "application/octet-stream",
      };
      if (msg?.type !== "istyping" && msg?.type !== "notyping") {
        headers.token = this.each;
      }

      const body = this.serializeMessageProto(msg);

      const res = await fetch(api.customerServiceFrontendUrlGateway + "/sendmessage", {
        method: "POST",
        headers,
        body,
      });
      
      if (!res.ok) {
        throw new Error(`HTTP error! status: ${res.status}`);
      }
      
      return res;
    },

    // Handle service button clicks with instant display
    async handleService(service) {
      const messageText = service;
      
      // Clear any existing text first
      this.text = "";
      this.showEmojiDialog = false;
      
      this.currentTime = this.formatTime();
      this.showTime = this.formatShowTime();
      
      const payload = {
        uid: this.each,
        touid: this.$route.query?.userData,
        content: this.compressString(messageText),
        receive: 1,
        type: "message",
        chattime: this.currentTime.toString(),
      };

      // Show message instantly
      this.sendMessageInstant(payload, {
        message: messageText
      });

      // Stop typing indicator
      if (this.isTyping) {
        this.isTyping = false;
      }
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
          const maxWidth = 1200;
          const maxHeight = 900;

          let targetWidth = img.width;
          let targetHeight = img.height;

          if (img.width > maxWidth || img.height > maxHeight) {
            const widthRatio = maxWidth / img.width;
            const heightRatio = maxHeight / img.height;
            const scaleRatio = Math.min(widthRatio, heightRatio);

            targetWidth = img.width * scaleRatio;
            targetHeight = img.height * scaleRatio;
          }
          
          canvas.width = targetWidth;
          canvas.height = targetHeight;
          const ctx = canvas.getContext("2d");
          ctx.imageSmoothingEnabled = true;
          ctx.imageSmoothingQuality = "high";
          ctx.drawImage(img, 0, 0, targetWidth, targetHeight);

          const webpQuality = 0.7;
          const webpDataUrl = canvas.toDataURL("image/webp", webpQuality);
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
              const maxWidth = 1200;
              const maxHeight = 900;

              let targetWidth = img.width;
              let targetHeight = img.height;

              if (img.width > maxWidth || img.height > maxHeight) {
                const widthRatio = maxWidth / img.width;
                const heightRatio = maxHeight / img.height;
                const scaleRatio = Math.min(widthRatio, heightRatio);

                targetWidth = img.width * scaleRatio;
                targetHeight = img.height * scaleRatio;
              }
              
              canvas.width = targetWidth;
              canvas.height = targetHeight;
              const ctx = canvas.getContext("2d");
              ctx.imageSmoothingEnabled = true;
              ctx.imageSmoothingQuality = "high";
              ctx.drawImage(img, 0, 0, targetWidth, targetHeight);

              const webpQuality = 0.7;
              const webpDataUrl = canvas.toDataURL("image/webp", webpQuality);
              this.images.push(webpDataUrl);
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
    
    // Clear intervals
    if (this.intervalId) {
      clearInterval(this.intervalId);
    }
  },
};
</script>

<style scoped>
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

/* Status indicators */
.status-indicator {
  margin-left: 5px;
  font-size: 10px;
}

.status-indicator.sending {
  color: #ffa500;
  animation: pulse 1.5s infinite;
}

.status-indicator.sent {
  color: #90ee90;
}

.status-indicator.delivered {
  color: #00ff00;
}

.status-indicator.failed {
  color: #ff4444;
}

@keyframes pulse {
  0% { opacity: 1; }
  50% { opacity: 0.5; }
  100% { opacity: 1; }
}

/* Failed message styling */
.message-failed {
  opacity: 0.7;
  background: linear-gradient(#4a3232, #2a1919) !important;
}

/* Retry buttons */
.retry-btn {
  display: block;
  margin-top: 5px;
  padding: 3px 8px;
  background: #ff4444;
  color: white;
  border: none;
  border-radius: 3px;
  font-size: 12px;
  cursor: pointer;
}

.retry-btn:hover {
  background: #ff6666;
}

.retry-btn-image {
  position: absolute;
  top: 5px;
  right: 5px;
  padding: 2px 6px;
  background: rgba(255, 68, 68, 0.8);
  color: white;
  border: none;
  border-radius: 3px;
  font-size: 10px;
  cursor: pointer;
}

/* Image upload progress */
.upload-progress {
  position: absolute;
  bottom: 5px;
  left: 5px;
  right: 5px;
  background: rgba(0, 0, 0, 0.7);
  border-radius: 3px;
  padding: 2px;
}

.progress-bar {
  background: rgba(255, 255, 255, 0.3);
  height: 4px;
  border-radius: 2px;
  overflow: hidden;
}

.progress-fill {
  background: #59bafc;
  height: 100%;
  transition: width 0.3s ease;
  border-radius: 2px;
}

/* Image sending state */
.image-sending {
  position: relative;
  opacity: 0.8;
}

.image-sending::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
}

.image-preview {
  margin-right: 4px;
  cursor: pointer;
  position: relative;
}

.image-preview .preview {
  width: 100px;
  height: 100px;
  margin-right: 10px;
  margin-top: 27px;
  border-radius: 8px;
  object-fit: cover;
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
  /* margin-left: 20px; */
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
  background-color: #fff;
  color: #1f2937;
  border: 1px solid rgb(240, 240, 240);
  padding: 10px 15px;
  border-radius: 3px;
  font-size: 15px;
  word-break: break-word;
  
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
  background-color: #3b82f6;
  color: #fff;
  border-radius: 3px;
  border: 1px solid rgb(240, 240, 240);
  margin-left: 30px;
  float: right;
  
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
  bottom: 95px;
  right: 10px;
  background: #ffffff;
  padding: 7px;
}

#weblivechatmain .web-livechat-footer {
  width: 100%;
  /* display: flex; */
  height: 100px;
  position: fixed;
  bottom: 0;
  padding: 7px 5px;
  background: #ffffff;
  border-top: 1px solid rgb(237, 237, 237);
  /* align-items: center; */
  padding: 7px;
   padding-bottom: calc(env(safe-area-inset-bottom) + 10px);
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
  height: 40px;
 
}

#weblivechatmain .text-input input {
  background: rgb(243, 244, 248);
  border: none;
  padding: 0px 10px;
   border-radius: 20px;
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
  background: linear-gradient(#59bafc, #59bafc);
  height: 40px;
  line-height: 40px;
}

.removeImage {
  position: relative;
  top: -44px;
  right: 11px;
  width: 18px;
  cursor: pointer;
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