<template>
  <div style="height: 100%;">
    <main v-if="!isNetworkDown" style="height: 100%;">
      <div class="loading_body">
        <!-- ../assets/images/homepage/main_loading.svg -->
        <img src="../src/assets/images/homepage/main_loading.svg" alt="" />
      </div>
    </main>
    <main v-if="isNetworkDown" style="height: 100%;">
      <router-view></router-view>
    </main>
  </div>
</template>

<style>
.loading_body {
  position: relative;
  width: 100%;
  height: 100vh;
  background-color: #ffffff;
}

.loading_body img {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100px;
}
</style>

<script>
import { Capacitor } from "@capacitor/core";

export default {
  // components: { Loading },
  data() {
    return {
      isLoading: true,
      isNetworkDown: navigator.onLine
    };
  },
  mounted() {
    this.isNetworkDown = navigator.onLine;
    this.isLoading = false;
    if (Capacitor.isNative) {
      document.documentElement.style.overflowY = "hidden";
      document.documentElement.style.overflow = "hidden";
    } else {
      document.documentElement.style.overflowY = "";
      document.documentElement.style.overflow = "";
    }
    document.body.style.background = "#fff";

    
    screen.orientation.addEventListener("change", (event) => {
        const angle = event.target.angle;
        if (angle > 0) {
          this.landscape = true;
          document.body.classList.add("padding-important");
        }
      });
  },
  created() {
    if (navigator.onLine == false) {
      this.isNetworkDown = navigator.onLine;
      this.isLoading = false;
    } else {
      this.isNetworkDown = navigator.onLine;
      this.isLoading = true;
    }
  }
};
</script>
<style scoped>
.padding-important {
  padding: 0px !important;
}
</style>
