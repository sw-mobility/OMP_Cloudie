import { createRouter, createWebHistory } from "vue-router";
import Cookies from "js-cookie";

// 연결할 각 컴포넌트 import (src/views 폴더 아래 컴포넌트)
import LoginView from "@/views/LoginView.vue";
import HomeView from "@/views/HomeView.vue";

// 라우터 설계
// requiresAuth true / 로그인이 필요한 페이지
// requiresAuth false / 로그인이 필요없는 페이지
const routes = [
  { path: "/login", name: "Login", component: LoginView },
  {
    path: "/home",
    name: "Home",
    component: HomeView,
    meta: { requiresAuth: true },
  },
  { path: "/:pathMatch(.*)*", redirect: "/login" },
];

// 라우터 생성
const router = createRouter({
  history: createWebHistory(),
  routes,
});

router.beforeEach((to, from, next) => {
  // JWT(HttpOnly 쿠키)는 스크립트에서 읽을 수 없으므로 화면용 사용자 정보 쿠키로 로그인 여부를 판단한다.
  // 실제 인증 검사는 서버에서 이루어진다.
  const loginUser = Cookies.get("user");
  if (to.meta.requiresAuth) {
    // 해당 라우트가 인증을 필요로 하는 페이지일 경우
    if (loginUser) {
      // 로그인 됨
      next();
    } else {
      // 로그인이 안됨
      next("/login");
    }
  } else {
    // 해당 라우트가 인증을 필요로 하는 페이지가 아닐 경우
    next();
  }
});

// 라우터 추출 (main.js에서 import)
export { router };
