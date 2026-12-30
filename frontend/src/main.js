import { createApp } from "vue";

// 전역 스타일 (reset, 폰트, 공통 입력 요소)
import "@/assets/styles/common.scss";

import App from "@/App.vue";
import store from "./store";

// 생성한 뷰 라우터 받아오기
import { router } from "@/router/index.js";

const app = createApp(App);
app.use(router);
app.use(store);
app.mount("#app");
