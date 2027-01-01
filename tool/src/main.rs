use std::{env, fs, path::Path};

fn size(p: &Path) -> u64 {
    match fs::symlink_metadata(p) {
        Ok(m) if m.is_dir() => fs::read_dir(p)
            .map(|d| d.flatten().map(|e| size(&e.path())).sum())
            .unwrap_or(0),
        Ok(m) => m.len(),
        Err(_) => 0,
    }
}

fn main() {
    let args: Vec<String> = env::args().skip(1).collect();
    match args.first().map(String::as_str) {
        Some("info") => {
            let mem = fs::read_to_string("/proc/meminfo").unwrap_or_default();
            println!("\x1b[38;5;208mRustDeck\x1b[0m ({})", env::consts::ARCH);
            for l in mem.lines().filter(|l| l.starts_with("MemTotal") || l.starts_with("MemAvail")) {
                println!("{l}");
            }
            let cpus = std::thread::available_parallelism().map_or(0, |n| n.get());
            println!("CPU cores: {cpus}");
        }
        Some("size") => {
            let dir = args.get(1).map_or(".", String::as_str);
            let mut list: Vec<(u64, String)> = fs::read_dir(dir)
                .map(|d| d.flatten()
                    .map(|e| (size(&e.path()), e.file_name().to_string_lossy().into_owned()))
                    .collect())
                .unwrap_or_default();
            list.sort_by(|a, b| b.0.cmp(&a.0));
            for (bytes, name) in list.iter().take(15) {
                println!("{:>9.1} MB  {name}", *bytes as f64 / 1_048_576.0);
            }
        }
        _ => println!("deck info        device info\ndeck size [DIR]  largest files and folders"),
    }
}
