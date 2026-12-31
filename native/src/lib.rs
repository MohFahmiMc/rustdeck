use std::ffi::{c_char, c_void, CStr};
use std::fs::{File, OpenOptions};
use std::os::fd::{FromRawFd, IntoRawFd};
use std::os::unix::{fs::OpenOptionsExt, process::CommandExt};
use std::process::Command;

extern "C" {
    fn posix_openpt(flags: i32) -> i32;
    fn grantpt(fd: i32) -> i32;
    fn unlockpt(fd: i32) -> i32;
    fn ptsname(fd: i32) -> *const c_char;
    fn setsid() -> i32;
    fn ioctl(fd: i32, req: i32, ...) -> i32;
}

fn open_shell() -> std::io::Result<i32> {
    unsafe {
        // O_RDWR | O_NOCTTY | O_CLOEXEC
        let fd = posix_openpt(2 | 0o400 | 0o2000000);
        if fd < 0 || grantpt(fd) != 0 || unlockpt(fd) != 0 {
            return Err(std::io::Error::last_os_error());
        }
        let master = File::from_raw_fd(fd);
        let name = CStr::from_ptr(ptsname(fd)).to_string_lossy().into_owned();
        let slave = OpenOptions::new().read(true).write(true).custom_flags(0o400).open(name)?;
        let mut cmd = Command::new("/system/bin/sh");
        cmd.arg("-i")
            .current_dir(std::env::var("HOME").unwrap_or("/".into()))
            .stdin(slave.try_clone()?)
            .stdout(slave.try_clone()?)
            .stderr(slave);
        cmd.pre_exec(|| {
            setsid();
            ioctl(0, 0x540E, 0); // TIOCSCTTY
            Ok(())
        });
        let mut child = cmd.spawn()?;
        std::thread::spawn(move || child.wait());
        Ok(master.into_raw_fd())
    }
}

#[no_mangle]
pub extern "C" fn Java_io_github_mohfahmimc_rustdeck_MainActivity_openShell(
    _env: *mut c_void,
    _class: *mut c_void,
) -> i32 {
    open_shell().unwrap_or(-1)
}
