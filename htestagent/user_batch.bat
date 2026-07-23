rem 创建用户
net user HTestAuto12 htestauto@2024 /add
net user HTestAuto13 htestauto@2024 /add
net user HTestAuto14 htestauto@2024 /add
net user HTestAuto15 htestauto@2024 /add
net user HTestAuto16 htestauto@2024 /add
net user HTestAuto17 htestauto@2024 /add
net user HTestAuto18 htestauto@2024 /add
net user HTestAuto19 htestauto@2024 /add
net user HTestAuto20 htestauto@2024 /add

rem 将用户添加到组中
net localgroup Administrators HTestAuto12 /add
net localgroup Administrators HTestAuto13 /add
net localgroup Administrators HTestAuto14 /add
net localgroup Administrators HTestAuto15 /add
net localgroup Administrators HTestAuto16 /add
net localgroup Administrators HTestAuto17 /add
net localgroup Administrators HTestAuto18 /add
net localgroup Administrators HTestAuto19 /add
net localgroup Administrators HTestAuto20 /add

@echo off

rem 设置或修改用户密码
net user HTestAuto01 123@qaz
net user HTestAuto02 123@qaz
net user HTestAuto03 123@qaz
net user HTestAuto04 123@qaz
net user HTestAuto05 123@qaz
net user HTestAuto06 123@qaz
net user HTestAuto07 123@qaz
net user HTestAuto08 123@qaz
net user HTestAuto09 123@qaz
net user HTestAuto10 123@qaz
net user HTestAuto11 123@qaz

rem 设置或修改用户信息
net user HTestAuto12 /fullname:"HTestAuto12" /comment:"自动化测试用户"
net user HTestAuto13 /fullname:"HTestAuto13" /comment:"自动化测试用户"
net user HTestAuto14 /fullname:"HTestAuto14" /comment:"自动化测试用户"
net user HTestAuto15 /fullname:"HTestAuto15" /comment:"自动化测试用户"
net user HTestAuto16 /fullname:"HTestAuto16" /comment:"自动化测试用户"
net user HTestAuto17 /fullname:"HTestAuto17" /comment:"自动化测试用户"
net user HTestAuto18 /fullname:"HTestAuto18" /comment:"自动化测试用户"
net user HTestAuto19 /fullname:"HTestAuto19" /comment:"自动化测试用户"
net user HTestAuto20 /fullname:"HTestAuto20" /comment:"自动化测试用户"

rem 设置或修改用户密码永不过期
wmic.exe UserAccount Where Name="HTestAuto12" Set PasswordExpires="false"
wmic.exe UserAccount Where Name="HTestAuto13" Set PasswordExpires="false"
wmic.exe UserAccount Where Name="HTestAuto14" Set PasswordExpires="false"
wmic.exe UserAccount Where Name="HTestAuto15" Set PasswordExpires="false"
wmic.exe UserAccount Where Name="HTestAuto16" Set PasswordExpires="false"
wmic.exe UserAccount Where Name="HTestAuto17" Set PasswordExpires="false"
wmic.exe UserAccount Where Name="HTestAuto18" Set PasswordExpires="false"
wmic.exe UserAccount Where Name="HTestAuto19" Set PasswordExpires="false"
wmic.exe UserAccount Where Name="HTestAuto20" Set PasswordExpires="false"

pause
