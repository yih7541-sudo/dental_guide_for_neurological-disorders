# 치과 가기 전에

© 2026 유일한. All rights reserved. 무단 복제·배포 및 앱 마켓 등록을 금지합니다. 자세한 내용은 [LICENSE](LICENSE)를 참고하세요.

신경계 질환(뇌전증·뇌졸중·파킨슨병·뇌성마비) 환자와 보호자를 위한 치과 교육 앱.

- 앱 화면: `app/src/main/assets/index.html`
- `main`에 푸시하면 GitHub Actions가 APK를 빌드해 **Releases**에 올립니다.

## 자동 업데이트
앱은 실행할 때마다 `app/src/main/assets/index.html`의 최신본을 GitHub에서 받아 와요.
화면 내용만 고칠 때는 이 파일만 수정해서 푸시하면 되고, APK를 다시 설치할 필요가 없어요.
내용을 고칠 때마다 파일 맨 위 `<!-- app-content-v1 build:N -->`의 **N을 1씩 올려야** 앱이 새 버전으로 받아들여요.
(번호가 더 큰 파일만 받기 때문에, GitHub 쪽에 예전 파일이 잠깐 남아 있어도 화면이 옛날로 돌아가지 않아요.)
