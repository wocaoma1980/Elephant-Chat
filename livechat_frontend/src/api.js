import axios from "axios";
import {
  Capacitor
} from '@capacitor/core';
import {
  router
} from './routes';
// const apiRoot  = '/api';
// const photoUrl = "http://localhost:8001"
// const avatarUrl = "http://localhost:8000"
// const photoUrl = "http://akapifrontend.loanbackend.xyz/api"
let frontendUrl, mobilefrontendUrl, photoUrl, apiRoot, avatarUrl, appUrl, photoBasePath, customerServiceUrl, customerServiceSocketUrl, customerSendMessageUrl, customerMyIPUrl, customerServiceFrontendUrl, customerServiceFrontendUrlGateway;

if (window.location.host === 'www.hualong.xyz') {
  frontendUrl = 'https://www.hualong.xyz/register?code=';
  mobilefrontendUrl = 'https://www.hualong.xyz/register?code=';
  photoUrl = "https://back.hualong.xyz";
  apiRoot = 'https://api.hualong.xyz/api';
  avatarUrl = 'https://api.hualong.xyz';
  appUrl = 'https://www.hualong.xyz';
  photoBasePath = 'https://static.hualong.xyz/webpFolders/akgaming';
} else if (window.location.host === 'newakfrontend.loanbackend.xyz') {
  frontendUrl = 'https://newakfrontend.loanbackend.xyz/register?code='
  mobilefrontendUrl = 'https://newakfrontend.loanbackend.xyz/register?code='
  photoUrl = "https://newakbackend.loanbackend.xyz"
  apiRoot = 'https://newapi.loanbackend.xyz/api';
  avatarUrl = 'https://newapi.loanbackend.xyz';
  appUrl = 'https://newakfrontend.loanbackend.xyz';
  photoBasePath = 'https://newapi.loanbackend.xyz';
} else if (window.location.host === 'www.hl008.me') {
  frontendUrl = 'https://hl008.me/register?code=';
  mobilefrontendUrl = 'https://hl008.me/register?code=';
  photoUrl = "https://back.hl008.me";
  apiRoot = 'https://api.hl008.me/api';
  avatarUrl = 'https://api.hl008.me';
  appUrl = 'https://hl008.me';
  photoBasePath = 'https://static.hl008.me/webpFolders/akgaming';
} else if (window.location.host === 'www.hl666666.xyz') {
  frontendUrl = 'https://hl666666.xyz/register?code=';
  mobilefrontendUrl = 'https://hl666666.xyz/register?code=';
  photoUrl = "https://back.hualong.xyz";
  apiRoot = 'https://api.hl666666.xyz/api';
  avatarUrl = 'https://api.hl666666.xyz';
  appUrl = 'https://hl666666.xyz';
  photoBasePath = 'https://static.hl666666.xyz/webpFolders/akgaming';
} else if (window.location.host === 'www.hl8888.vip') {
  frontendUrl = 'https://hl8888.vip/register?code=';
  mobilefrontendUrl = 'https://hl8888.vip/register?code=';
  photoUrl = "https://back.hl8888.vip";
  apiRoot = 'https://api.hl8888.vip/api';
  avatarUrl = 'https://api.hl8888.vip';
  appUrl = 'https://hl8888.vip';
  photoBasePath = 'https://static.hl8888.vip/webpFolders/akgaming';
} else {
  frontendUrl = 'https://www.hualong.xyz/register?code=';
  mobilefrontendUrl = 'https://www.hualong.xyz/register?code=';
  photoUrl = "https://back.hualong.xyz";
  apiRoot = 'https://api.hualong.xyz/api';
  avatarUrl = 'https://api.hualong.xyz';
  appUrl = 'https://www.hualong.xyz';
  photoBasePath = 'https://static.hualong.xyz/webpFolders/akgaming';
}

customerServiceUrl = window.__APP_CONFIG__?.CUSTOMER_SERVICE_URL || "";
customerServiceSocketUrl = window.__APP_CONFIG__?.CUSTOMER_SERVICE_SOCKET_URL || "";
customerSendMessageUrl = window.__APP_CONFIG__?.CUSTOMER_SEND_MESSAGE_URL || "";
customerMyIPUrl = window.__APP_CONFIG__?.CUSTOMER_MYIP_URL || "";
customerServiceFrontendUrl = window.__APP_CONFIG__?.CUSTOMER_SERVICE_FRONTEND_URL || customerServiceUrl;
customerServiceFrontendUrlGateway = window.__APP_CONFIG__?.CUSTOMER_SERVICE_FRONTEND_URL_GATEWAY || "";



if (Capacitor.isNative) {
  frontendUrl = 'https://www.hualong.xyz/register?code=';
  mobilefrontendUrl = 'https://www.hualong.xyz/register?code=';
  photoUrl = "https://back.hualong.xyz";
  apiRoot = 'https://api.hualong.xyz/api';
  avatarUrl = 'https://api.hualong.xyz';
  appUrl = 'https://www.hualong.xyz';
  photoBasePath = 'https://static.hualong.xyz/webpFolders/akgaming';
}
photoUrl = "";
// apiRoot = 'http://localhost:8000/api';

const version = '1.24';
const objectToQueryString = (obj) => {
  return Object.keys(obj).map(key => key + '=' + obj[key]).join('&');
}

const doRequest = async (path, params, method, activeToken) => {

  const options = {
    method, headers: {}
  }
  // console.log("chkparams", path, params, method, activeToken);
  if (params) {
    if (method == 'GET') {
      path += '?' + objectToQueryString(params)
      // console.log("chk options get", options)
    } else {
      options.data = params;
    }
  }
  if (activeToken) {
    options.headers = {
      Authorization: `Bearer ${activeToken}`,
      'content-type': 'multipart/form-data',
      method: 'HEAD',
      mode: 'no-cors',
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Headers": "Origin, X-Requested-With, Content-Type, Accept",
    };
  }

  return axios({
    method: httpMethods, url: apiRoot + path, data: params, headers: options.headers
  }).then((res) => {
    localStorage.removeItem('accessdenied_error');
    if (res.status === 204) {
      return undefined;
    }
    if (res.status === 403) {
      activeToken = null;
    }

    if (res?.data?.code == '1003') {
      console.log(res?.data?.code)

      localStorage.setItem('accessdenied_error', res?.data?.info);
      if (window.location.href.indexOf('/accessdenied') === -1) {
        router.push("/accessdenied");
      }
    }

    // Store the latest app version in localStorage
    localStorage.setItem('appVersion', appVersion);
    console.log('App version:', appVersion);
    return res;
  });
}
const get = (path, params, token) => {
  return doRequest(path, params, 'GET', token);
}

const post = (path, params, token) => {
  return doRequest(path, params, 'POST', token);
}

export default {
  mobilefrontendUrl,
  frontendUrl,
  avatarUrl,
  photoUrl,
  appUrl,
  get,
  post,
  apiRoot,
  version,
  photoBasePath,
  customerServiceUrl,
  customerServiceSocketUrl,
  customerSendMessageUrl,
  customerMyIPUrl,
  customerServiceFrontendUrl,
  customerServiceFrontendUrlGateway
}
