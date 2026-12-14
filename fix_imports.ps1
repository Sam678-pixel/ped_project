$files = Get-ChildItem -Recurse -Filter *.java -Path "D:\projet_Soutenance\ped\src\test\java"
$count = 0
foreach ($file in $files) {
    $content = [System.IO.File]::ReadAllText($file.FullName)
    $original = $content
    if ($content -notmatch 'import fonea\.ped\.usecase\.\*;' -and $content -match '^package fonea\.ped\.test;') {
        $content = $content -replace '(^package fonea\.ped\.test;)', '$1' + [environment]::NewLine + 'import fonea.ped.usecase.*;'
        if ($content -ne $original) {
            [System.IO.File]::WriteAllText($file.FullName, $content)
            $count++
        }
    }
}
Write-Host "Fichiers de test modifiés : $count"
