PlayerHeadDrop (Paper 26.2 / Java 25)

[PC에서 빌드]
1. JDK 25 와 Maven 설치
2. 이 폴더에서:  mvn package
3. target/PlayerHeadDrop.jar 를 서버 plugins 폴더에 넣고 서버 재시작

[설치 없이 빌드 - GitHub Actions]
1. GitHub에 새 저장소를 만들고 이 폴더의 파일을 전부 업로드
   (.github/workflows/build.yml 포함)
2. Actions 탭 -> Build -> 완료되면 Artifacts 의 PlayerHeadDrop 다운로드
3. 압축을 풀면 나오는 PlayerHeadDrop.jar 를 plugins 폴더에 넣기
