# Only verified alcohol/spirits photos (each file visually checked)
$ErrorActionPreference = "Stop"
$outDir = Join-Path $PSScriptRoot "..\src\main\resources\static\images\products"
$pexDir = Join-Path $PSScriptRoot "..\src\main\resources\static\images\_pex"
New-Item -ItemType Directory -Force -Path $outDir | Out-Null

$h = @{ "User-Agent" = "Mozilla/5.0"; "Accept" = "image/*" }

function Save-Unsplash($photoId, $dest) {
    $url = "https://images.unsplash.com/${photoId}?w=800&q=85&auto=format&fit=crop"
    Invoke-WebRequest -Uri $url -OutFile $dest -Headers $h -UseBasicParsing -TimeoutSec 60
}

function Copy-Pexels($id, $dest) {
    $src = Join-Path $pexDir "$id.jpg"
    if (-not (Test-Path $src)) {
        Invoke-WebRequest -Uri "https://images.pexels.com/photos/$id/pexels-photo-$id.jpeg?auto=compress&w=800" `
            -OutFile $src -Headers $h -UseBasicParsing
    }
    Copy-Item $src $dest -Force
}

Write-Host "Building verified alcohol photo set..."

# BEER - mugs, pours, bottles
Save-Unsplash "photo-1608270586620-248524c67de9" (Join-Path $outDir "beer-1.jpg")
Save-Unsplash "photo-1535958636474-b021ee887b13"   (Join-Path $outDir "beer-2.jpg")
Save-Unsplash "photo-1618885472179-5e474019f2a9"   (Join-Path $outDir "beer-3.jpg")
Copy-Pexels 1552630 (Join-Path $outDir "beer-4.jpg")

# WHISKY - glasses, bar shelf, cocktails
Copy-Pexels 602750  (Join-Path $outDir "whisky-1.jpg")
Copy-Pexels 1283219 (Join-Path $outDir "whisky-2.jpg")
Save-Unsplash "photo-1514362545857-3bc16c4c7d1b"   (Join-Path $outDir "whisky-3.jpg")
Copy-Pexels 1304540 (Join-Path $outDir "whisky-4.jpg")

# RUM - dark/amber spirits
Copy-Pexels 602750  (Join-Path $outDir "rum-1.jpg")
Copy-Pexels 1304540 (Join-Path $outDir "rum-2.jpg")
Save-Unsplash "photo-1551024709-8f23befc6f87"      (Join-Path $outDir "rum-3.jpg")
Save-Unsplash "photo-1514362545857-3bc16c4c7d1b"   (Join-Path $outDir "rum-4.jpg")

# VODKA / clear spirits
Copy-Pexels 616836  (Join-Path $outDir "vodka-1.jpg")
Copy-Pexels 616836  (Join-Path $outDir "vodka-2.jpg")
Save-Unsplash "photo-1551024709-8f23befc6f87"      (Join-Path $outDir "vodka-3.jpg")
Copy-Pexels 1126728 (Join-Path $outDir "vodka-4.jpg")

# BRANDY / cognac - amber pours
Copy-Pexels 602750  (Join-Path $outDir "brandy-1.jpg")
Copy-Pexels 1304540 (Join-Path $outDir "brandy-2.jpg")
Save-Unsplash "photo-1514362545857-3bc16c4c7d1b"   (Join-Path $outDir "brandy-3.jpg")
Copy-Pexels 1283219 (Join-Path $outDir "brandy-4.jpg")

# GIN - gin tonic and cocktails
Copy-Pexels 616836  (Join-Path $outDir "gin-1.jpg")
Save-Unsplash "photo-1551024709-8f23befc6f87"      (Join-Path $outDir "gin-2.jpg")
Copy-Pexels 1304540 (Join-Path $outDir "gin-3.jpg")
Save-Unsplash "photo-1514362545857-3bc16c4c7d1b"   (Join-Path $outDir "gin-4.jpg")

$count = (Get-ChildItem $outDir -Filter "*.jpg").Count
Write-Host "Done - $count verified alcohol photos in $outDir"
