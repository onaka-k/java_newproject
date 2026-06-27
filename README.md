# Java Demo Application

Java 17 / Spring Boot / Gradle による教材用デモアプリケーションです。

## 要件

- Java 17以上
- Gradle 8.8以上

## ビルド

```bash
./gradlew clean build
```

生成されるjar:
- `build/libs/java_demo-0.0.1-SNAPSHOT.jar`

## 起動

### gradle 経由での実行
```bash
./gradlew bootRun
```

### jar ファイルでの実行
```bash
java -jar build/libs/java_demo-0.0.1-SNAPSHOT.jar
```

ブラウザで `http://localhost:8080` を開くと、「demo起動中」と表示されます。

## GitHub Actions でのリリース

タグをpushすると自動でビルドして GitHub Releases に添付します。

```bash
git tag v1.0.0
git push origin v1.0.0
```

リリース成果物: `java_demo-v1.0.0.jar`
