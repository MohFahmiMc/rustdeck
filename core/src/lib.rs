use std::fs::File;
use std::io::{self, Read, Write};
use std::os::fd::FromRawFd;
use std::os::unix::process::CommandExt;
use std::process::{Child, Command, Stdio};

pub struct Session {
    pty: File,
    child: Child,
    screen: vt100::Parser,
}

impl Session {
    pub fn spawn(program: &str, args: &[&str], rows: u16, cols: u16) -> io::Result<Self> {
        let (mut master, mut slave) = (0, 0);
        let mut size = libc::winsize { ws_row: rows, ws_col: cols, ws_xpixel: 0, ws_ypixel: 0 };
        let ok = unsafe {
            libc::openpty(&mut master, &mut slave, std::ptr::null_mut(),
                std::ptr::null_mut(), &mut size)
        };
        if ok != 0 {
            return Err(io::Error::last_os_error());
        }
        let (pty, tty) = unsafe {
            libc::fcntl(master, libc::F_SETFD, libc::FD_CLOEXEC);
            (File::from_raw_fd(master), File::from_raw_fd(slave))
        };
        let child = {
            let mut cmd = Command::new(program);
            cmd.args(args)
                .env("TERM", "xterm-256color")
                .stdin(Stdio::from(tty.try_clone()?))
                .stdout(Stdio::from(tty.try_clone()?))
                .stderr(Stdio::from(tty));
            unsafe {
                cmd.pre_exec(|| {
                    libc::setsid();
                    libc::ioctl(0, libc::TIOCSCTTY as _, 0);
                    Ok(())
                });
            }
            cmd.spawn()?
        };
        Ok(Self { pty, child, screen: vt100::Parser::new(rows, cols, 2000) })
    }

    pub fn send(&mut self, data: &[u8]) -> io::Result<()> {
        self.pty.write_all(data)
    }

    /// Reads once from the shell. Returns false when it has closed.
    pub fn pump(&mut self) -> bool {
        let mut buf = [0u8; 4096];
        match self.pty.read(&mut buf) {
            Ok(0) | Err(_) => false,
            Ok(n) => {
                self.screen.process(&buf[..n]);
                true
            }
        }
    }

    pub fn text(&self) -> String {
        self.screen.screen().contents()
    }

    pub fn wait(&mut self) -> io::Result<()> {
        self.child.wait().map(|_| ())
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn shell_output_reaches_screen() {
        let mut s = Session::spawn("/bin/sh", &["-c", "printf '\\033[31mhalo\\033[0m'"], 24, 80)
            .unwrap();
        while s.pump() {}
        s.wait().unwrap();
        assert!(s.text().contains("halo"));
    }
}
