# CodeClip

macOS 메시지 앱에 새로 도착한 문자에서 인증번호와 `PW` 값을 찾아 메뉴 막대에서 클릭해 복사하는 개인용 유틸리티입니다.

## 기술 구성

- Kotlin/JVM 21
- Java AWT `SystemTray`
- SQLite JDBC (Messages의 기존 `chat.db`를 읽기 전용으로 조회)
- Gradle

## IntelliJ에서 실행

1. IntelliJ IDEA에서 이 `codeclip` 폴더를 엽니다.
2. Gradle 프로젝트 가져오기를 허용합니다.
3. `CodeClipAppKt`의 `main` 함수를 실행합니다.
4. 시스템 설정 → 개인정보 보호 및 보안 → 전체 디스크 접근 권한에서 IntelliJ IDEA를 허용합니다.
5. IntelliJ를 완전히 종료한 뒤 다시 열어 앱을 실행합니다.

앱 실행 이후 도착한 새 문자만 처리합니다. 인증번호 또는 비밀번호는 디스크나 로그에 저장하지 않으며 5분 동안만 메모리에 유지합니다.

## 현재 지원 형식

```text
[인증번호:354873] 사용자본인 인증번호를 입력해주세요
[APPM] HOST : server, ID : root, PW : TL^b
```

비밀번호는 메뉴에서 일부 가려서 표시하고, 메뉴 항목을 클릭할 때 원문을 클립보드에 복사합니다.

## 독립 앱 만들기

다음 Gradle 작업을 실행하면 IntelliJ 없이 실행 가능한 앱이 생성됩니다.

```bash
./gradlew clean test packageApp
```

생성 위치:

```text
build/package/CodeClip.app
```

`CodeClip.app`을 `/Applications`로 옮긴 뒤 시스템 설정의 다음 두 곳에서 설정합니다.

1. 개인정보 보호 및 보안 → 전체 디스크 접근 권한 → CodeClip 허용
2. 일반 → 로그인 항목 및 확장 프로그램 → 로그인 시 열기 → CodeClip 추가

IntelliJ에서 실행할 때 받은 전체 디스크 접근 권한은 독립된 `CodeClip.app`에 승계되지 않으므로 앱을 별도로 허용해야 합니다.

## 제한 사항

- Apple은 수신 메시지를 읽는 공개 API를 제공하지 않으므로 Messages 내부 DB 구조가 변경되면 수정이 필요할 수 있습니다.
- 현재 `message.text`에 저장된 일반 문자만 처리합니다. `attributedBody`에만 저장된 메시지는 후속 버전에서 지원할 수 있습니다.
- 개인용 로컬 유틸리티를 전제로 하며 Mac App Store 배포용 구조가 아닙니다.
