import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 用后端同一个加密器（BCrypt）算口令哈希，供基线种子回填管理员口令。
 *
 * <p>不要直接执行本文件，用仓库根目录的封装脚本：
 * <pre>
 * ./scripts/hash-password.ps1 '你的口令'   # Windows
 * ./scripts/hash-password.sh  '你的口令'   # bash
 * </pre>
 *
 * <p>脚手架不内置任何默认口令：口令由使用者自行决定，哈希也只打印到终端，不写入仓库。
 *
 * @author aohee@163.com
 */
public final class PasswordHash {

    public static void main(String[] args) {
        if (args.length != 1 || args[0].isBlank()) {
            System.err.println("用法: PasswordHash <明文口令>");
            System.exit(1);
        }
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        System.out.println(encoder.encode(args[0]));
    }

    private PasswordHash() {
    }
}
