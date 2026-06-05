# 客户端和服务端的证书验证

## 生成证书

具体请参考creat_cert.sh脚本，需要特别注意的是，生成证书的时候，CN字段，需要指定IP地址和域名。

* 如果是本地测试，CN字段需要指定localhost
* 如果是部署在云主机上，CN字段需要指定云主机的IP地址和域名

否则运行时会出错。

## 在证书中，加入设备序列号

```
O = {工厂代号}
OU = {序列号}
```

## 证书中的字段
* C（Country Name）所在国家字母简称，如中国：CN
* ST（State or Province Name), 所在省份简称, 如 Beijing
* L （Locality Name）所在城市
* O（Organization Name）公司或者机构名称
* OU（Organizational Unit Name）部门简称
* CN（Common Name）公用名称
  对于 SSL 证书，一般为网站域名；
  而对于代码签名证书则为申请单位名称；
  而对于客户端证书则为证书申请者的姓名

## 其他常用字段：
* E (Email) 电子邮件简称
* G 多个姓名字段简称
* Description 字段, 描述介绍
* Phone 字段，电话号码：格式要求 + 国家区号 城市区号 电话号码，如： +86 732 88888888
* STREET 字段地址
* PostalCode 字段，邮政编码
