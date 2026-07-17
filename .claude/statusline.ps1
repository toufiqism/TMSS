# Carcopolo Claude Code statusLine
# Output: <model> | <git branch> | ctx <pct>%
# Reads session JSON from stdin (Claude Code Status event).
$ErrorActionPreference = 'SilentlyContinue'

$raw = [Console]::In.ReadToEnd()
try { $data = $raw | ConvertFrom-Json } catch { $data = $null }

# --- model ---
$model = $data.model.display_name
if (-not $model) { $model = 'Claude' }

# --- cwd ---
$dir = $data.workspace.current_dir
if (-not $dir) { $dir = $data.cwd }
if (-not $dir) { $dir = (Get-Location).Path }

# --- git branch ---
$branch = git -C "$dir" rev-parse --abbrev-ref HEAD 2>$null
if (-not $branch) { $branch = 'no-git' }
$branch = "$branch".Trim()

# --- context % used ---
$ctx = '?'
$tp = $data.transcript_path
if ($tp -and (Test-Path -LiteralPath $tp)) {
    $lines = Get-Content -LiteralPath $tp -Tail 250
    $used = $null
    for ($i = $lines.Count - 1; $i -ge 0; $i--) {
        $obj = $null
        try { $obj = $lines[$i] | ConvertFrom-Json } catch { continue }
        $u = $obj.message.usage
        if ($u) {
            $tot = [int]$u.input_tokens + [int]$u.cache_read_input_tokens + [int]$u.cache_creation_input_tokens
            if ($tot -gt 0) { $used = $tot; break }
        }
    }
    if ($used) {
        # Account uses the 1M context window (matches /context).
        $window = 1000000
        $pct = [math]::Round(($used / $window) * 100)
        if ($pct -lt 0) { $pct = 0 }
        $ctx = "$pct"
    }
}

Write-Output "$model | $branch | ctx $ctx%"
