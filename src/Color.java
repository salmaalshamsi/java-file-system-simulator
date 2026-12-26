public class Color {
/*References
   Kaplan, D. (2012). Ansi.java – ANSI escape code
   helper for Java console coloring.From:
    https://gist.github.com/dainkaplan/4651352 */
        public static final String SANE = "\u001B[0m";
        public static final String BLACK = "\u001B[30m";
        public static final String RED = "\u001B[31m";
        public static final String GREEN = "\u001B[32m";
        public static final String YELLOW = "\u001B[33m";
        public static final String BLUE = "\u001B[34m";
        public static final String MAGENTA = "\u001B[35m";
        public static final String CYAN = "\u001B[36m";
        public static final String WHITE = "\u001B[37m";
        private final String codes_str;
        public Color(String... codes) {
            StringBuilder sb = new StringBuilder();
            for (String code : codes) {
                sb.append(code);
            }
            this.codes_str = sb.toString();
        }
    public static String green(String text) {
        return GREEN + text + SANE;
    }
    public static String CYAN(String text) {
        return CYAN + text + SANE;
    }
    public static String YELLOW(String text) {
        return YELLOW + text + SANE;
    }
    public static String BLUE(String text) {
        return BLUE + text + SANE;
    }
    public static String MAGENTA(String text) {
        return MAGENTA + text + SANE;
    }
    public static String RED(String text) {
        return RED + text + SANE;
    }
    public String colorize(String original) {
            return codes_str + original + SANE;
        }
    }
