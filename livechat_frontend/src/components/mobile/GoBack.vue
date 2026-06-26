<template>
  <div class="d-flex align-items-center goback-bg text-white">
    <div class="col-3 d-flex align-items-center">
      <span class="bi bi-chevron-left" @click="goBack" style="width: 100%"></span>
      <div class="pl-3" v-if="imageUrl">
        <img
          src="../../assets/mobile_images/personal_center/home.webp"
          alt=""
          style="vertical-align: top"
        />
      </div>
    </div>
    <div class="col-6 justify-content-center text-center" style="font-size: 14px">
      {{ title }}
    </div>
    <div
      class="col-3 text-center"
      v-if="button"
      @click="logout()"
      style="cursor: pointer"
    >
      {{ $t("message." + button) }}
    </div>
  </div>
</template>
<script>
import { AppLauncher } from '@capacitor/app-launcher';
import { router } from "../../routes";

export default {
  name: "GoBack",
  props: ["title", "imageUrl", "button"],
  data() {
    return {
      token: localStorage.getItem("token") ? localStorage.getItem("token") : "",
      // isIosMobile: false
    };
  },
  mounted() {
    var langvar = localStorage.getItem("lang");
    if (this?.$i18n?.locale && langvar) {
      this.$i18n.locale = langvar;
    }
  },
  methods: {
    goBack() {
      const appName = this.$route.query?.appName;
      if (appName === 'hualong' || appName === 'hl9999' || appName === 'aladdin') {
        // window.location.href = appName + "://";
        // window.location.href = "intent://hualong.com/#Intent;scheme=hualong;package=com.hualong.app;end";
        this.openApp();

      } else {
        this.$router.go(-1);
      }
    },
    async openApp () {
      await AppLauncher.openUrl({ url: 'com.hualong.myapp://' });
    },
    gohome() {
      router.push("home");
    },
    goSetting() {
      router.push("account_setting");
    },
    logout() {
      localStorage.removeItem("token");
      localStorage.removeItem("loginData");
      router.push("/home");

      //     await api.post('/index/logout', {}, this.token)
      //         .then((res) => {
      //             if (res.data.code == 1) {
      //                 var logo = localStorage.getItem('logo');
      //                 var language = localStorage.getItem('lang')
      //                 localStorage.clear()
      //                 localStorage.setItem('lang', language)
      //                 localStorage.setItem('logo', logo);
      //                 router.push('/home')
      //             } else {
      //                 this.$toast.error(res.data.info, {
      //                     position: 'bottom',
      //                     duration: 3000
      //                 });
      //                 var logo = localStorage.getItem('logo');
      //                 var language = localStorage.getItem('lang')
      //                 localStorage.clear()
      //                 localStorage.setItem('lang', language)
      //                 localStorage.setItem('logo', logo);
      //                 this.token = ''
      //                 router.push('/home')
      //             }
      //         }).catch(error => {
      //             if (error.response) {
      //                 this.$toast.error(error.response.data.message, {
      //                     position: 'bottom',
      //                     duration: 3000
      //                 });
      //             }
      //         })
    },
  },
};
</script>
<style lang="scss" scoped>
.goback-bg {
  background-color: #3d3d49;
  top: 16px;
  right: 0;
  left: 0;
  z-index: 50;
  position: sticky;
  height: 7vh;
}
</style>
