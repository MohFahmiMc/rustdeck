use std::io::{self, Write};
use std::process::Command;

fn main() {
    loop {
        let dir = std::env::current_dir().unwrap_or_default();
        print!("deck {}> ", dir.display());
        io::stdout().flush().ok();

        let mut line = String::new();
        if io::stdin().read_line(&mut line).unwrap_or(0) == 0 {
            break;
        }
        let mut parts = line.split_whitespace();
        let Some(cmd) = parts.next() else { continue };
        let args: Vec<&str> = parts.collect();

        match cmd {
            "exit" => break,
            "cd" => {
                let home = std::env::var("HOME").unwrap_or_default();
                let target = args.first().map_or(home.as_str(), |s| *s);
                if let Err(e) = std::env::set_current_dir(target) {
                    eprintln!("cd: {e}");
                }
            }
            _ => {
                if let Err(e) = Command::new(cmd).args(&args).status() {
                    eprintln!("{cmd}: {e}");
                }
            }
        }
    }
}
