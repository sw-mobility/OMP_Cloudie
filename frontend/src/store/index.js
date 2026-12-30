import { createStore } from "vuex";
import axios from "axios";
import Cookies from "js-cookie";
import conf from "@/assets/js/conf";

// JWT 는 서버가 HttpOnly 쿠키로 내려주며, 스크립트에서는 읽거나 저장하지 않는다.
// 여기서는 화면 표시에 필요한 사용자 정보(이름, 팀 등)만 "user" 쿠키에 보관한다.
function createUserData() {
  const userCookie = Cookies.get("user");
  if (userCookie != undefined && userCookie != null) {
    try {
      const getUser = JSON.parse(userCookie);
      return {
        memId: getUser.memId,
        auth: getUser.auth,
        lastLogin: getUser.lastLogin,
        name: getUser.name,
        profileImage: getUser.profileImage,
        email: getUser.email,
        teamName: getUser.teamName,
      };
    } catch (error) {
      return undefined;
    }
  }
}

const store = createStore({
  state: {
    user: null,
    isLoggedIn: false,
    userData: createUserData(),
  },
  mutations: {
    SET_USER(state, user) {
      state.user = user;
      Cookies.set("user", JSON.stringify(user), { expires: 4 / 24 }); // 화면 표시용 사용자 정보, 4시간 유효 기간 설정
    },
    LOGIN(state) {
      state.isLoggedIn = true;
    },
    LOGOUT(state) {
      state.user = null;
      state.isLoggedIn = false;
      Cookies.remove("user"); // 로그아웃 시 쿠키 삭제
    },
  },
  actions: {
    async login({ commit }, credentials) {
      try {
        // 로그인 API 호출
        const url = conf.getBffBaseURL() + "/auth/login";
        const response = await axios.post(url, credentials, {
          headers: {
            "Content-Type": "application/json", // Set the appropriate Content-Type header
          },
          withCredentials: true, // 서버가 내려주는 HttpOnly 쿠키(JWT)를 브라우저가 저장하도록 허용
        });

        // 응답 본문에는 토큰이 없고, 화면 표시용 사용자 정보만 들어 있다.
        const user = response.data.data;

        // Vuex Store에 유저 정보 저장
        commit("SET_USER", user);
        commit("LOGIN");
      } catch (error) {
        console.error("로그인 실패:", error);
        throw error;
      }
    },
    async logout({ commit }) {
      try {
        // 서버에서 토큰을 만료 처리하고 HttpOnly 쿠키를 삭제
        const url = conf.getBffBaseURL() + "/auth/logout";
        await axios.post(url, {}, { withCredentials: true });
      } catch (error) {
        console.error("로그아웃 요청 실패:", error);
      }
      commit("LOGOUT");
    },
  },
  getters: {
    isLoggedIn(state) {
      return state.isLoggedIn;
    },
    getUserData(state) {
      return state.userData;
    },
  },
});

export default store;
