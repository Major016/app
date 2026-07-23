# 获取所有名为 python 的进程
$processes = Get-Process -Name python -ErrorAction SilentlyContinue

# 检查是否有匹配的进程
if ($processes) {
    # 终止每个匹配的进程
    foreach ($process in $processes) {
        Stop-Process -Id $process.Id -Force
        Write-Output "process killed: $($process.Name) (PID: $($process.Id))"
    }
}

# 用户名列表
$users = @(
    @{ Username = "htestauto01"; Password = "123@qaz" },
    @{ Username = "htestauto02"; Password = "123@qaz" },
    @{ Username = "htestauto03"; Password = "123@qaz" },
    @{ Username = "htestauto04"; Password = "123@qaz" },
    @{ Username = "htestauto05"; Password = "123@qaz" },
    @{ Username = "htestauto06"; Password = "123@qaz" },
    @{ Username = "htestauto07"; Password = "123@qaz" },
    @{ Username = "htestauto08"; Password = "123@qaz" },
    @{ Username = "htestauto09"; Password = "123@qaz" },
    @{ Username = "htestauto10"; Password = "123@qaz" },
    @{ Username = "htestauto11"; Password = "123@qaz" },
    @{ Username = "htestauto12"; Password = "123@qaz" },
    @{ Username = "htestauto13"; Password = "123@qaz" },
    @{ Username = "htestauto14"; Password = "123@qaz" },
    @{ Username = "htestauto15"; Password = "123@qaz" },
    @{ Username = "htestauto16"; Password = "123@qaz" },
    @{ Username = "htestauto17"; Password = "123@qaz" },
    @{ Username = "htestauto18"; Password = "123@qaz" },
    @{ Username = "htestauto19"; Password = "123@qaz" },
    @{ Username = "htestauto20"; Password = "123@qaz" }
)

# 循环启动进程
foreach ($user in $users) {
	Start-Sleep -Seconds 1
	# Start-Sleep -Milliseconds 500
    $Username = $user.Username
    $Password = $user.Password | ConvertTo-SecureString -AsPlainText -Force
    $Credential = New-Object System.Management.Automation.PSCredential ($Username, $Password)
	# Start-Process -FilePath "D:\shares\jinctest\start_agent.bat" -Credential $Credential
    Start-Process -FilePath "python" -ArgumentList "D:\shares\jinctest\htestagent.py" -Credential $Credential
	Write-Output "service started: $($Username)"
}
