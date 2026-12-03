# 치과 가기 전에

신경계 질환(뇌전증·뇌졸중·파킨슨병·뇌성마비) 환자와 보호자를 위한 치과 교육 앱.

- 앱 화면: `app/src/main/assets/index.html`
- `main`에 푸시하면 GitHub Actions가 APK를 빌드해 **Releases**에 올립니다.

## 자동 업데이트
앱은 실행할 때마다 `app/src/main/assets/index.html`의 최신본을 GitHub에서 받아 와요.
화면 내용만 고칠 때는 이 파일만 수정해서 푸시하면 되고, APK를 다시 설치할 필요가 없어요.
(파일 맨 위의 `app-content-v1` 표시는 지우지 마세요. 앱이 올바른 파일인지 확인하는 표시예요.)
