#!/bin/bash

echo "步骤 1：生成根证书（Root CA） "

# 生成根私钥
openssl genpkey -algorithm RSA -out root-ca-key.pem

# 生成根证书请求
openssl req -new -key root-ca-key.pem -out root-ca-csr.pem -subj "/CN=test.geekcity.cn"

# 自签名生成根证书
openssl x509 -req -in root-ca-csr.pem -signkey root-ca-key.pem -out root-ca-cert.pem \
 -extfile <(printf "basicConstraints=CA:TRUE\nsubjectKeyIdentifier=hash\nauthorityKeyIdentifier=keyid,issuer\nsubjectAltName=DNS:test.geekcity.cn")

echo "步骤 2：生成中级证书（Intermediate CA） "

# 生成中级私钥
openssl genpkey -algorithm RSA -out intermediate-ca-key.pem

# 生成中级证书请求
openssl req -new -key intermediate-ca-key.pem -out intermediate-ca-csr.pem -subj "/CN=test.geekcity.cn"

# 使用根证书签名生成中级证书
openssl x509 -req -in intermediate-ca-csr.pem -CA root-ca-cert.pem -CAkey root-ca-key.pem -out intermediate-ca-cert.pem -CAcreateserial \
 -extfile <(printf "basicConstraints=CA:TRUE\nsubjectKeyIdentifier=hash\nauthorityKeyIdentifier=keyid,issuer\nsubjectAltName=DNS:test.geekcity.cn")

echo "步骤 3：生成服务端证书 "

# 生成服务端私钥
openssl genpkey -algorithm RSA -out server-key.pem

# 生成服务端证书请求
openssl req -new -key server-key.pem -out server-csr.pem -subj "/CN=test.geekcity.cn"

# 使用中级证书签名生成服务端证书
openssl x509 -req -in server-csr.pem -CA intermediate-ca-cert.pem -CAkey intermediate-ca-key.pem -out server-cert.pem -CAcreateserial \
 -extfile <(printf "basicConstraints=CA:TRUE\nsubjectKeyIdentifier=hash\nauthorityKeyIdentifier=keyid,issuer\nsubjectAltName=DNS:test.geekcity.cn")

echo "步骤 4：生成终端证书 1 "

# 生成终端私钥
openssl genpkey -algorithm RSA -out client1-key.pem

# 生成终端证书请求
openssl req -new -key client1-key.pem -out client1-csr.pem -subj "/CN=AA"

# 使用中级证书签名生成终端证书
openssl x509 -req -in client1-csr.pem -CA intermediate-ca-cert.pem -CAkey intermediate-ca-key.pem -out client1-cert.pem -CAcreateserial

echo "步骤 5：生成终端证书 2 "

# 生成终端私钥
openssl genpkey -algorithm RSA -out client2-key.pem

# 生成终端证书请求
openssl req -new -key client2-key.pem -out client2-csr.pem -subj "/CN=AB"

# 使用中级证书签名生成终端证书
openssl x509 -req -in client2-csr.pem -CA intermediate-ca-cert.pem -CAkey intermediate-ca-key.pem -out client2-cert.pem -CAcreateserial