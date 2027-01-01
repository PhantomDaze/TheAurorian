# 发布任务：1.19.2 → 2.7.7 / 1.20.1 → 1.0.7（仅构建产出 jar 到 Downloads）

状态：完成（未提交，按用户要求不 commit/push/tag）

## 背景
上一轮 agent 只把 1.19.2 的 gradle.properties 改成 2.7.7，随后把 gradle build 用 nohup 放后台并结束回合，
进程被 systemd scope SIGTERM 杀掉（/tmp/build-1192.log 仅 3 行，无 gradle 进程，无 2.7.7 jar）。

## 步骤
1. 1.19.2：确认 mod_version=1.19.2-2.7.7 → 前台 `sh ./gradlew build --offline` → 验证 jar → 复制到 ~/Downloads
2. 1.20.1f：改 mod_version=1.20.1-1.0.6 → 1.0.7 → 同上
3. 两者均**不** commit / push / tag。

## 约束
- 构建必须前台阻塞，禁止 nohup / & / setsid。
- JAVA_HOME=/usr/lib/jvm/zulu-17，`sh ./gradlew`，`--offline`，不加 -x test。
- 不动 Aurorian(1.21.1) 与 verify/。

## 记录 / 未决
- （随进度更新）
