<template>
  <div id="homeWrap">
    <div class="home_box">
      <strong>로그인되었습니다</strong>
      <span v-if="userData">{{ userData.name }} ({{ userData.email }})</span>
      <div class="btn_wrap">
        <button type="button" id="logoutBtn" @click="logoutAction">로그아웃</button>
      </div>
    </div>
  </div>
</template>

<script>
import { mapActions, mapGetters } from "vuex";

export default {
  name: "HomeView",
  computed: {
    ...mapGetters({ userData: "getUserData" }),
  },
  methods: {
    ...mapActions(["logout"]),
    async logoutAction() {
      await this.logout();
      this.$router.push("/login");
    },
  },
};
</script>

<style lang="scss" scoped>
#homeWrap {
  min-width: 1440px;
  width: 100%;
  height: 100vh;
  background-color: $bgColor;
  position: relative;
  .home_box {
    width: 440px;
    text-align: center;
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    strong {
      display: block;
      font-size: 30px;
      line-height: 35px;
      font-weight: $bold;
      margin-bottom: 11px;
    }
    span {
      color: $placeHolderColor;
      line-height: 18px;
    }
    .btn_wrap {
      margin-top: 50px;
    }
    #logoutBtn {
      width: 100%;
      height: 50px;
      font-size: 17px;
      font-weight: $bold;
      color: $whiteColor;
      background-color: $mainColor;
      border-radius: 10px;
    }
  }
}
</style>
