# 0) 事前条件
# - AWS CLI 設定済み（aws configure or SSO）
# - IAM権限: ecr:GetAuthorizationToken, ecr:CreateRepository, ecr:PutImage, ecr:UploadLayerPart など

# 1) 変数
$REGION = "ap-northeast-1"
$REPO   = "java-newproject"
$TAG    = "v1"
$ACCOUNT_ID = aws sts get-caller-identity --query Account --output text
$IMAGE = "${ACCOUNT_ID}.dkr.ecr.${REGION}.amazonaws.com/${REPO}:${TAG}"

# 2) ECR リポジトリ作成（初回のみ）
$null = aws ecr describe-repositories --repository-names $REPO --region $REGION 2>$null
if ($LASTEXITCODE -ne 0) {
  aws ecr create-repository --repository-name $REPO --region $REGION | Out-Null
}

# 3) ECRログイン用パスワード取得
$ECR_PASSWORD = aws ecr get-login-password --region $REGION

# 4) Docker不要で ECR へ push（Jib）
$gradleArgs = @(
  'jib',
  "-PecrImage=$IMAGE",
  '-PecrUsername=AWS',
  "-PecrPassword=$ECR_PASSWORD"
)

& .\gradlew.bat @gradleArgs

# 5) push確認
aws ecr describe-images --repository-name $REPO --region $REGION --query "imageDetails[].imageTags"