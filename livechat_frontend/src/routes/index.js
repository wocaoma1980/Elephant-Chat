import { createRouter, createWebHistory } from 'vue-router'
import LiveChat from "../pages/LiveChat.vue";
import { isMobile } from '../helper'
import  HelloWorld  from "../components/HelloWorld.vue"

const routes = [
  {
    path: "/",
    name: LiveChat,
    component: () => import("@/pages/LiveChat.vue")
  },{
    path: "/checkstatus",
    name: "CheckStatus",
    component: HelloWorld,  // Map the /checkstatus route to the HelloWorld component
  },
];

export const router = createRouter({
  history: createWebHistory(),
  routes,
  linkActiveClass: 'route-active-link'
});

router.beforeEach(async (to, from, next) => {
  // console.log("Navigating from:", document.referrer);
  // console.log("Navigating to:", to.fullPath);
  const currentUrl = window.location.href;
  const url = new URL(currentUrl);
  const normalizedUrl = `${url.hostname}${url.pathname}`; // Normalize by excluding protocol and query params

  const specifiedUrls = [
    // "localhost/"
    "customerservice99.xyz/",
  ];

  if (specifiedUrls.includes(normalizedUrl)) {
    const queryParams = url.search;
    const newUrl = `https://www.customerservice99.xyz/${queryParams}`;
    window.location.href = newUrl;
  } else {
    next();
  }
});