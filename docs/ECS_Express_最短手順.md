# AWS ECS Express モード 最短手順

この手順は、すでに ECR に push 済みのイメージを使って、AWS コンソールの Express モードで最短起動するためのものです。

対象イメージ例:
363936863128.dkr.ecr.ap-northeast-1.amazonaws.com/java-newproject:v1

## 1. 事前確認

1. AWS コンソールにログイン済みであること。
2. リージョンが ap-northeast-1 であること。
3. ECR にイメージが存在すること。

確認コマンド:
aws ecr describe-images --repository-name java-newproject --region ap-northeast-1 --query "imageDetails[].imageTags"

## 2. ECS Express でサービス作成

1. AWS コンソールで ECS を開く。
2. Create service を選択。
3. Launch type は Fargate を選択。
4. 設定モードで Express を選択。
5. Container image に以下を指定。
   363936863128.dkr.ecr.ap-northeast-1.amazonaws.com/java-newproject:v1
6. Container port に 8080 を指定。
7. Desired tasks は 1。
8. Public access を有効化する。
9. Load balancer は Application Load Balancer を選択。
10. Health check path は /login にする。
11. ヘルスチェックの成功コードは 200 のままにする。
12. Service を作成する。

## 3. 環境変数の設定

Express の画面で環境変数を追加する。

1. SPRING_PROFILES_ACTIVE = prod
2. SPRING_DATASOURCE_URL = jdbc:sqlite:/tmp/demo.db
3. SERVER_PORT = 8080

注意:
SQLite ファイルは /tmp 配下に作成されるため、タスク再作成で消える。
デモ用途ならこのままで問題ない。

## 4. 動作確認

1. Service が Stable になるまで待つ。
2. Load balancer の DNS 名を開く。
3. ログイン画面が表示されれば成功。

## 5. ログ確認

1. ECS Service から Tasks を開く。
2. 実行中タスクの Logs を確認する。
3. 起動エラー時は CloudWatch Logs の /ecs/java-newproject を確認する。

## 6. よくある失敗

1. イメージ指定ミス
   タグ名が v1 以外になっていないか確認する。
2. ポート不一致
   コンテナポート 8080 と ALB 設定が一致しているか確認する。
3. 権限不足
   タスク実行ロールに ECR 読み取り権限があるか確認する。
4. ヘルスチェック 302
   未認証の /portal や / はリダイレクトになるため、ヘルスチェックは /login を使う。

将来、専用の健康確認エンドポイントを追加できるなら、/healthz を作成してヘルスチェックに使うとより安全。

## 7. 更新デプロイ

新しいイメージを push した後、同じ Service で新タグを指定して Deploy する。

例:
363936863128.dkr.ecr.ap-northeast-1.amazonaws.com/java-newproject:v2

以上で、ECS Express モードで最小構成の起動ができます。
