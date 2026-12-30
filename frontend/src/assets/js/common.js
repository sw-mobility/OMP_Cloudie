import Cookies from "js-cookie";

const common = {
  // 로그인 후 이동할 화면
  goHome() {
    location.href = "/home";
  },
  // 이미 로그인한 상태면 로그인 화면 대신 홈으로 이동
  async loginCheck() {
    const user = Cookies.get("user");
    if (typeof user !== "undefined" && user !== null && user !== "") {
      location.href = "/home";
    }
  },
};

export default common;
