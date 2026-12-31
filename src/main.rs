use std::os::unix::process::CommandExt;
use std::{env, fs, path::Path, process::Command};

const RC: &str = r##"# Konfigurasi RustDeck, bebas diedit
[ -f "$PREFIX/etc/bash.bashrc" ] && . "$PREFIX/etc/bash.bashrc"
[ -f ~/.bashrc ] && . ~/.bashrc
HISTFILE=~/.rustdeck_history
alias ll='ls -la --color=auto'
alias ls='ls --color=auto'
alias deck=rustdeck
branch() { git branch --show-current 2>/dev/null | sed 's/.*/ (&)/'; }
PS1='\[\e[1;38;5;208m\]deck\[\e[0m\] \[\e[1;36m\]\w\[\e[33m\]$(branch)\[\e[0m\] ❯ '
printf '\e[1;38;5;208m\n  🦀 Selamat datang di RustDeck\e[0m\n\n'
printf '  deck help          daftar fitur HP\n'
printf '  pkg install NAMA   pasang paket\n'
printf '  ~/.rustdeckrc      atur tampilan\n\n'
"##;

const HELP: &str = "deck battery          info baterai
deck toast TEKS       pesan singkat
deck notify TEKS      notifikasi
deck vibrate          getar
deck torch on|off     senter
deck clip [TEKS]      salin / lihat clipboard
deck say TEKS         baca teks
deck storage          izin penyimpanan";

fn run(cmd: &str, args: &[&str]) {
    if let Err(e) = Command::new(cmd).args(args).status() {
        eprintln!("{cmd}: {e} (coba: pkg install termux-api)");
    }
}

fn main() {
    let args: Vec<String> = env::args().skip(1).collect();
    let args: Vec<&str> = args.iter().map(String::as_str).collect();

    match args.as_slice() {
        [] => {
            let rc = format!("{}/.rustdeckrc", env::var("HOME").unwrap_or_default());
            if !Path::new(&rc).exists() {
                if let Err(e) = fs::write(&rc, RC) {
                    eprintln!("gagal menulis {rc}: {e}");
                }
            }
            let e = Command::new("bash").args(["--rcfile", &rc, "-i"]).exec();
            eprintln!("bash: {e}");
        }
        ["battery"] => run("termux-battery-status", &[]),
        ["toast", text @ ..] => run("termux-toast", text),
        ["notify", text @ ..] => run("termux-notification", &["-t", "RustDeck", "-c", &text.join(" ")]),
        ["vibrate"] => run("termux-vibrate", &[]),
        ["torch", state] => run("termux-torch", &[state]),
        ["clip"] => run("termux-clipboard-get", &[]),
        ["clip", text @ ..] => run("termux-clipboard-set", text),
        ["say", text @ ..] => run("termux-tts-speak", text),
        ["storage"] => run("termux-setup-storage", &[]),
        _ => println!("{HELP}"),
    }
}
