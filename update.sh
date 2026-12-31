set -e
git add .
git commit -m "${1:-update}" || true
git push
gh workflow run ci.yml
sleep 8
id=$(gh run list --workflow ci.yml --limit 1 --json databaseId -q '.[0].databaseId')
gh run watch "$id" --exit-status
rm -rf ~/deck-dl
gh run download "$id" -n rustdeck -D ~/deck-dl
install -m 755 ~/deck-dl/rustdeck $PREFIX/bin/rustdeck
echo "Selesai, ketik: rustdeck"
