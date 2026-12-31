use std::os::unix::process::CommandExt;
use std::{env, fs, path::Path, process::Command};

const RC: &str = r##"# RustDeck config, edit freely
[ -f "$PREFIX/etc/bash.bashrc" ] && . "$PREFIX/etc/bash.bashrc"
[ -f ~/.bashrc ] && . ~/.bashrc
HISTFILE=~/.rustdeck_history
HISTSIZE=5000
shopt -s autocd cdspell histappend
alias ls='ls --color=auto'
alias ll='ls -la'
alias ..='cd ..'
alias gs='git status'
alias deck=rustdeck
mkcd() { mkdir -p "$1" && cd "$1"; }
branch() { git branch --show-current 2>/dev/null | sed 's/.*/ (&)/'; }
PS1='\[\e[1;38;5;208m\]deck\[\e[0m\] \[\e[1;36m\]\w\[\e[33m\]$(branch)\[\e[0m\] ❯ '
printf '\e[1;38;5;208m\n  🦀 Welcome to RustDeck\e[0m\n  by MohFahmiMc\n\n'
printf '  deck help          phone features\n'
printf '  pkg install NAME   install packages\n'
printf '  ~/.rustdeckrc      customize\n\n'
"##;

// (name, program, description)
const TOOLS: &[(&str, &str, &str)] = &[
    ("battery", "termux-battery-status", "battery info"),
    ("toast", "termux-toast", "show a short message"),
    ("vibrate", "termux-vibrate", "vibrate"),
    ("torch", "termux-torch", "flashlight on|off"),
    ("say", "termux-tts-speak", "text to speech"),
    ("volume", "termux-volume", "view or set volume"),
    ("brightness", "termux-brightness", "set 0-255"),
    ("location", "termux-location", "current location"),
    ("wifi", "termux-wifi-connectioninfo", "Wi-Fi info"),
    ("photo", "termux-camera-photo", "take a photo: FILE"),
    ("share", "termux-share", "share a file"),
    ("open", "termux-open", "open a file or URL"),
    ("download", "termux-download", "download a URL"),
    ("wallpaper", "termux-wallpaper", "set wallpaper: -f FILE"),
    ("finger", "termux-fingerprint", "fingerprint check"),
    ("storage", "termux-setup-storage", "allow storage access"),
    ("awake", "termux-wake-lock", "keep CPU awake"),
    ("sleep", "termux-wake-unlock", "release wake lock"),
];

fn run(cmd: &str, args: &[&str]) {
    if let Err(e) = Command::new(cmd).args(args).status() {
        eprintln!("{cmd}: {e} (is it installed? try: pkg install termux-api)");
    }
}

fn help() {
    println!("\x1b[1;38;5;208mRustDeck commands\x1b[0m");
    for (name, _, about) in TOOLS {
        println!("  deck {name:<12}{about}");
    }
    println!("  deck notify      send a notification: TEXT");
    println!("  deck clip        show clipboard, or copy TEXT");
    println!("  deck serve       web server here: [PORT] (needs python)");
    println!("  deck info        system info");
    println!("  deck update      rebuild and install");
    println!("  deck version     show version");
}

fn main() {
    let args: Vec<String> = env::args().skip(1).collect();
    let args: Vec<&str> = args.iter().map(String::as_str).collect();
    let home = env::var("HOME").unwrap_or_default();

    match args.as_slice() {
        [] => {
            let rc = format!("{home}/.rustdeckrc");
            if !Path::new(&rc).exists() {
                if let Err(e) = fs::write(&rc, RC) {
                    eprintln!("cannot write {rc}: {e}");
                }
            }
            let e = Command::new("bash").args(["--rcfile", &rc, "-i"]).exec();
            eprintln!("bash: {e}");
        }
        ["notify", text @ ..] => run("termux-notification", &["-t", "RustDeck", "-c", &text.join(" ")]),
        ["clip"] => run("termux-clipboard-get", &[]),
        ["clip", text @ ..] => run("termux-clipboard-set", text),
        ["serve"] => run("python", &["-m", "http.server", "8080", "-b", "127.0.0.1"]),
        ["serve", port] => run("python", &["-m", "http.server", port, "-b", "127.0.0.1"]),
        ["info"] => {
            run("uname", &["-mo"]);
            run("uptime", &[]);
            run("df", &["-h", &home]);
        }
        ["update"] => run("bash", &["-c", "cd ~/rustdeck && bash update.sh"]),
        ["version"] => println!("RustDeck {}", env!("CARGO_PKG_VERSION")),
        [name, rest @ ..] => match TOOLS.iter().find(|t| t.0 == *name) {
            Some((_, program, _)) => run(program, rest),
            None => help(),
        },
    }
}
