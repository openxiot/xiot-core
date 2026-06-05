#!/bin/sh

echo "+-------------------------------------------------------------------------+"
echo "| 步骤 1: 生成根证书                                                        |"
echo "+-------------------------------------------------------------------------+"

echo '1.  生成根证书密钥库'
keytool -genkeypair -validity 36500 -keyalg EC -keypass xxxxxx -storepass xxxxxx -dname "CN=localhost,C=CN,OU=bj" -alias rootca -keystore root.jks
keytool -list -keystore root.jks -keypass xxxxxx -storepass xxxxxx -v

echo '2. 从根证书密钥库导出根证书(DER编码格式)'
keytool -exportcert -validity 36500 -alias rootca -file root-cert.cer -keystore root.jks -keypass xxxxxx -storepass xxxxxx
echo '3.1 导出PEM编码证书'
keytool -exportcert -validity 36500 -alias rootca -file root-cert.pem -keystore root.jks -keypass xxxxxx -storepass xxxxxx -rfc

echo "+-------------------------------------------------------------------------+"
echo "| 步骤 2: 生成中级证书                                                       |"
echo "+-------------------------------------------------------------------------+"

echo '1. 生成二级证书密钥库'
keytool -genkeypair -validity 36500 -keyalg EC -keypass yyyyyy -storepass yyyyyy -dname "CN=localhost,C=CN,OU=bj" -alias intermediateca -keystore intermediate.jks

echo '2. 从二级证书密钥库中生成证书请求'
keytool -certreq -alias intermediateca -file intermediate.csr -keystore intermediate.jks -keypass yyyyyy -storepass yyyyyy

echo '3. 使用根证书签发证书(DER编码格式)'
keytool -gencert -validity 36500 -alias rootca -infile intermediate.csr -outfile intermediate-cert.cer -keystore root.jks -keypass xxxxxx -storepass xxxxxx

echo '4. 导入二级证书到密钥库中'
keytool -importcert -alias rootca -file root-cert.cer -keystore intermediate.jks -storepass yyyyyy -keypass yyyyyy -noprompt
keytool -importcert -alias intermediateca -file intermediate-cert.cer -keystore intermediate.jks -storepass yyyyyy -keypass yyyyyy -noprompt
keytool -list -alias intermediateca -v -keystore intermediate.jks -storepass yyyyyy

echo '5.1 导出PEM编码证书'
keytool -gencert -validity 36500 -alias rootca -infile intermediate.csr -outfile intermediate-cert.pem -keystore root.jks -keypass xxxxxx -storepass xxxxxx -rfc

echo "+-------------------------------------------------------------------------+"
echo "| 步骤 3：生成服务端证书                                                     |"
echo "+-------------------------------------------------------------------------+"

echo '1. 生成服务端证书密钥库'
#keytool -genkeypair -alias serverca -keyalg EC -validity 36500 -keystore server.jks -keypass zzzzzz -storepass zzzzzz -dname "CN=*.mesh.njhx.com,C=CN,OU=njhx"
keytool -genkeypair -alias serverca -keyalg EC -validity 36500 -keystore server.jks -keypass zzzzzz -storepass zzzzzz -dname "CN=localhost,C=CN,OU=bj"

echo '2. 生成服务端证书请求'
keytool -certreq -alias serverca -file server.csr -keystore server.jks -keypass zzzzzz -storepass zzzzzz

echo '3. 用二级证书签发服务端证书（DER编码）'
keytool -gencert -alias intermediateca -infile server.csr -outfile server-cert.cer -keystore intermediate.jks -keypass yyyyyy -storepass yyyyyy

echo '4. 导入服务端证书到密钥库中'
keytool -importcert -alias serverca -file server-cert.cer -keystore server.jks -storepass zzzzzz -noprompt
keytool -importcert -alias rootca -file root-cert.cer -keystore server.jks -storepass zzzzzz -noprompt

echo '5.1 导出PEM编码证书'
keytool -v -exportcert -rfc -keystore server.jks -keypass zzzzzz -storepass zzzzzz -alias serverca -file server-cert.pem

echo '5.2 导出PEM编码私钥'
keytool -v -importkeystore -srckeystore server.jks -srcstorepass zzzzzz -srckeypass zzzzzz -srcalias serverca -destkeystore server-key.p12 -deststoretype PKCS12 -keypass zzzzzz -storepass zzzzzz
openssl pkcs12 -in server-key.p12 -nocerts -nodes -out server-key.pem -passin pass:zzzzzz

echo "+-------------------------------------------------------------------------+"
echo "| 步骤 4：生成终端证书 1                                                     |"
echo "+-------------------------------------------------------------------------+"

echo '1. 生成终端证书密钥库'
keytool -genkeypair -alias client1ca -keyalg EC -validity 36500 -keystore client1.jks -keypass zzzzzz -storepass zzzzzz -dname "CN=localhost,C=CN,OU=bj"

echo '2. 生成终端证书请求'
keytool -certreq -alias client1ca -file client1.csr -keystore client1.jks -keypass zzzzzz -storepass zzzzzz

echo '3. 用二级证书签发用户证书（DER编码）'
keytool -gencert -alias intermediateca -infile client1.csr -outfile client1-cert.cer -keystore intermediate.jks -keypass yyyyyy -storepass yyyyyy

echo '4. 导入终端证书到密钥库中'
keytool -importcert -alias client1ca -file client1-cert.cer -keystore client1.jks -storepass zzzzzz -noprompt
keytool -importcert -alias rootca -file root-cert.cer -keystore client1.jks -storepass zzzzzz -noprompt

echo '5.1 导出PEM编码证书'
keytool -v -exportcert -rfc -keystore client1.jks -keypass zzzzzz -storepass zzzzzz -alias client1ca -file client1-cert.pem

echo '5.2 导出PEM编码私钥'
keytool -v -importkeystore -srckeystore client1.jks -srcstorepass zzzzzz -srckeypass zzzzzz -srcalias client1ca -destkeystore client1-key.p12 -deststoretype PKCS12 -keypass zzzzzz -storepass zzzzzz
openssl pkcs12 -in client1-key.p12 -nocerts -nodes -out client1-key.pem -passin pass:zzzzzz


#echo '5. 将JKS转为BKS, for android'
#keytool -importkeystore -alias userca -srckeystore user.jks -destkeystore user.bks -srcstoretype JKS -deststoretype BKS -srcstorepass zzzzzz -srckeypass zzzzzz -deststorepass zzzzzz -destkeypass zzzzzz -provider org.bouncycastle.jce.provider.BouncyCastleProvider -providerpath path_to_bcprov-jdk18on-1.71.1.jar
#keytool -list -v -keystore user.bks -storepass zzzzzz -keypass zzzzzz -storetype BKS -provider org.bouncycastle.jce.provider.BouncyCastleProvider -providerpath path_to_bcprov-jdk18on-1.71.1.jar

#echo "步骤 5：生成终端证书 2 "
