// API(BFF) 서버 주소
// 환경변수 VUE_APP_API_BASE_URL 로 설정합니다. (.env 파일 참고)
const bffBaseURL = process.env.VUE_APP_API_BASE_URL || 'http://localhost:8080';

const conf = {
    getBffBaseURL() {
        return bffBaseURL;
    },
}

export default conf ;
