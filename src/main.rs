use rustyline::completion::FilenameCompleter;
use rustyline::history::DefaultHistory;
use rustyline::{error::ReadlineError, Completer, Editor, Helper, Highlighter, Hinter, Validator};
use std::{env, process::Command};

#[derive(Helper, Completer, Hinter, Highlighter, Validator)]
struct Deck {
    #[rustyline(Completer)]
    files: FilenameCompleter,
}

extern "C" {
    fn signal(sig: i32, handler: extern "C" fn(i32)) -> usize;
}
extern "C" fn noop(_: i32) {}

fn main() -> rustyline::Result<()> {
    // Ctrl+C menghentikan perintah, bukan RustDeck
    unsafe { signal(2, noop) };

    let home = env::var("HOME").unwrap_or_default();
    let history = format!("{home}/.rustdeck_history");
    let mut rl = Editor::<Deck, DefaultHistory>::new()?;
    rl.set_helper(Some(Deck { files: FilenameCompleter::new() }));
    let _ = rl.load_history(&history);

    loop {
        let dir = env::current_dir().unwrap_or_default();
        let prompt = format!("deck {}> ", dir.display().to_string().replace(&home, "~"));
        let line = match rl.readline(&prompt) {
            Ok(l) => l.trim().to_string(),
            Err(ReadlineError::Interrupted) => continue,
            Err(_) => break,
        };
        if line.is_empty() {
            continue;
        }
        let _ = rl.add_history_entry(line.as_str());

        if line == "exit" {
            break;
        } else if line == "cd" || line.starts_with("cd ") {
            let arg = line[2..].trim();
            let target = if arg.is_empty() { home.clone() } else { arg.replacen('~', &home, 1) };
            if let Err(e) = env::set_current_dir(target) {
                eprintln!("cd: {e}");
            }
        } else if let Err(e) = Command::new("bash").arg("-c").arg(&line).status() {
            eprintln!("bash: {e}");
        }
    }
    let _ = rl.save_history(&history);
    Ok(())
}
