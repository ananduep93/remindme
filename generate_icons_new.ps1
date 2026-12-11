Add-Type -AssemblyName System.Drawing

$srcPath = "C:\Users\admin\Documents\Aqua Mate\app_logo_new.png"
$resDir = "C:\Users\admin\Documents\Aqua Mate\app\src\main\res"

$bgColor = [System.Drawing.Color]::FromArgb(255, 0, 0, 0) # Pure Black #000000

$src = [System.Drawing.Bitmap]::FromFile($srcPath)

function Generate-AdaptiveForeground {
    param($outPath)
    $canvasSize = 1080
    $bmp = New-Object System.Drawing.Bitmap($canvasSize, $canvasSize, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    $g.Clear([System.Drawing.Color]::Transparent)

    # In the original 736x736, the circle is ~396px (~54%).
    # In a 1080x1080 canvas, if we scale the 736 image up to 1080, the circle becomes 396 * (1080/736) = 580px!
    # 580px is well within the 720px safe zone (between 580 and 720 gives a perfect 70px breathing room all around inside the mask!).
    $targetSize = 1080
    $offset = 0
    $destRect = New-Object System.Drawing.Rectangle($offset, $offset, $targetSize, $targetSize)
    $srcRect = New-Object System.Drawing.Rectangle(0, 0, $src.Width, $src.Height)

    $g.DrawImage($src, $destRect, $srcRect, [System.Drawing.GraphicsUnit]::Pixel)
    $g.Dispose()

    $bmp.Save($outPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Output "Created: $outPath"
}

function Generate-LegacyIcon {
    param($size, $outPath, $isRound)
    $bmp = New-Object System.Drawing.Bitmap($size, $size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $g = [System.Drawing.Graphics]::FromImage($bmp)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
    $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality

    if ($isRound) {
        $g.Clear([System.Drawing.Color]::Transparent)
        $path = New-Object System.Drawing.Drawing2D.GraphicsPath
        $path.AddEllipse(0, 0, $size, $size)
        $g.SetClip($path)
        $brush = New-Object System.Drawing.SolidBrush($bgColor)
        $g.FillEllipse($brush, 0, 0, $size, $size)
        $brush.Dispose()
    } else {
        $g.Clear($bgColor)
    }

    $destRect = New-Object System.Drawing.Rectangle(0, 0, $size, $size)
    $srcRect = New-Object System.Drawing.Rectangle(0, 0, $src.Width, $src.Height)
    $g.DrawImage($src, $destRect, $srcRect, [System.Drawing.GraphicsUnit]::Pixel)
    $g.Dispose()

    $bmp.Save($outPath, [System.Drawing.Imaging.ImageFormat]::Png)
    $bmp.Dispose()
    Write-Output "Created: $outPath ($size x $size, round=$isRound)"
}

# 1. Adaptive foreground bitmap
$fgPath = Join-Path $resDir "drawable-nodpi\ic_launcher_foreground_bitmap.png"
Generate-AdaptiveForeground -outPath $fgPath

# 2. Legacy icons for each density
$densities = @{
    "mipmap-mdpi" = 48
    "mipmap-hdpi" = 72
    "mipmap-xhdpi" = 96
    "mipmap-xxhdpi" = 144
    "mipmap-xxxhdpi" = 192
}

foreach ($entry in $densities.GetEnumerator()) {
    $dir = Join-Path $resDir $entry.Key
    $size = $entry.Value
    Generate-LegacyIcon -size $size -outPath (Join-Path $dir "ic_launcher.png") -isRound $false
    Generate-LegacyIcon -size $size -outPath (Join-Path $dir "ic_launcher_round.png") -isRound $true
}

$src.Dispose()
Write-Output "All icons generated with new logo!"
