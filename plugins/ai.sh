#!/data/data/com.termux/files/usr/bin/bash
command -v jq >/dev/null && command -v curl >/dev/null || pkg install -y jq curl
k=$HOME/.config/rustdeck/anthropic.key
if [ ! -s "$k" ]; then
  read -rsp "Anthropic API key: " key; echo
  mkdir -p "${k%/*}"; (umask 077; echo "$key" > "$k")
fi
[ $# -eq 0 ] && { echo "Usage: rp-ai QUESTION"; exit 0; }
body=$(jq -n --arg q "$*" '{model:"claude-haiku-5-5",max_tokens:1000,messages:[{role:"user",content:$q}]}')
curl -sS https://api.anthropic.com/v1/messages \
  -H "x-api-key: $(cat "$k")" -H "anthropic-version: 2023-06-01" \
  -H "content-type: application/json" -d "$body" |
  jq -r '.error.message // (.content[] | select(.type=="text") | .text)'
