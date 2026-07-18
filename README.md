# Java Demo Application

Java 17 / Spring Boot / Gradle による AIコーディング教材用テンプレートです。

## 要件

- Java 17以上
- Gradle 8.8以上

## 含まれるライブラリ

- **Spring Data JPA** - ORM (データベースアクセス)
- **HikariCP** - JDBC コネクションプール（自動設定）
- **SQLite** - ファイルベースのデータベース
- **Lombok** - ボイラープレートコード削減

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

## データベース

SQLite がファイルベースで `demo.db` に保存されます。
HikariCP による自動コネクションプーリングが有効です。

## 追加デモ画面

ログイン後のポータル画面から、PDF/画像をアップロードして 1 つの PDF に結合するデモ画面へ遷移できます。

- 入口: `/portal/pdf-merge`
- 対応ファイル: PDF、画像
- 変換結果: 別タブで開いて確認可能

## 実装課題

このプロジェクトを拡張してください：

### 課題1: ログイン機能の実装
Spring Security を使用して、以下を実装してください：

1. **build.gradle に依存ライブラリを追加**
   ```gradle
   implementation 'org.springframework.boot:spring-boot-starter-security'
   implementation 'org.springframework.boot:spring-boot-starter-thymeleaf'
   testImplementation 'org.springframework.security:spring-security-test'
   ```

2. SecurityConfig クラスを作成し、Spring Security の設定を行う

3. ログイン画面（login.html）を作成

4. ポータル画面（portal.html）を作成

5. ログイン～ポータル表示～ログオフのフローを実装

**要件：**
- ログインユーザー: user / password
- ログイン後は /portal にリダイレクト
- ログオフボタンでセッション削除
- ログインなしで /portal にアクセスすると /login にリダイレクト

### 課題2: ユーザー情報をデータベースに保存（オプション）
- User エンティティを作成
- UserRepository を作成（Spring Data JPA）
- 起動時にサンプルユーザーをDBに挿入

## デプロイ手順（ECR / ECS）

ECR へのイメージ push や ECS へのデプロイ手順は、README ではなく専用ドキュメントを参照してください。

- ECR/ECS の最短起動手順: `docs/ECS_Express_最短手順.md`

補足:
- デプロイ用スクリプト: `ecrinstall.ps1`

## GitHub Actions でのリリース

タグをpushすると自動でビルドして GitHub Releases に添付します。

```bash
git tag v1.0.0
git push origin v1.0.0
```

リリース成果物: `java_demo-v1.0.0.jar`
