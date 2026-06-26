import {
	createApp
} from 'vue'
import {
	router
} from './routes'
import {
	createI18n
} from 'vue-i18n';
import mitt from 'mitt'
import App from './App.vue'
import Vue3Marquee from 'vue3-marquee'
import VueToast from 'vue-toast-notification';
import 'vue-toast-notification/dist/theme-default.css';
import messages from './message';
import VueLazyload from 'vue-lazyload';
import photoBasePath from './api';
import PrimeVue from 'primevue/config';
//bootstrap
import "bootstrap/dist/css/bootstrap.min.css"
import "bootstrap-icons/font/bootstrap-icons.css";
import VueTelInput from 'vue-tel-input';
import 'vue-tel-input/vue-tel-input.css';
import 'primevue/resources/themes/aura-light-green/theme.css';
import './assets/bootstrap-icons-fix.css'; // <- This line is crucial

const emitter = mitt()

const i18n = createI18n({
	locale: 'zh_cn',
	messages,
});

import {
	Capacitor
} from '@capacitor/core';

const app = createApp(App)

app.config.globalProperties.emitter = emitter

app.config.globalProperties.$formatLangForSBO = lang => {
	if (lang == 'en') {
		return 'en'
	} else if (lang == 'myan') {
		return 'my-mm'
	} else if (lang == 'thai') {
		return 'th-th'
	} else if (lang == 'vietnam') {
		return 'vi-vn'
	} else {
		return 'zh-cn'
	}
}
app.config.globalProperties.$getImageUrl = imagePath => {
	// Check if the imagePath is a full URL
	if (imagePath.startsWith('http://') || imagePath.startsWith('https://')) {
		return imagePath; // Return the imagePath as is
	} else {
		return `${photoBasePath.photoBasePath}/` + imagePath; // Append basePath to imagePath
	}
}

import loadimage from './assets/loading.gif';
import errorimage from './assets/not-found.webp';
app.use(router).use(VueToast).use(Vue3Marquee).use(i18n).use(VueTelInput).use(PrimeVue).use(VueLazyload, {
		preLoad: 1.3,
		error: errorimage,
		loading: loadimage,
		attempt: 1
}).mount('#app')
if (Capacitor.isNative) {
	localStorage.setItem('isHiddenApp', 'true'); // Convert the boolean to a string before storing
	import('@capacitor/browser');
}

import "jquery/dist/jquery.min.js"
import "bootstrap/dist/js/bootstrap.bundle.min.js"
import "popper.js/dist/popper.js"
// import "bootstrap/dist/js/bootstrap.min.js"
import "bootstrap-select/dist/js/bootstrap-select.min.js"
// import 'mdb-ui-kit';
