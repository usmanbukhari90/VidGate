package VIDGATE;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.util.*;
import java.util.Base64;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.imageio.ImageIO;


public class VideoDownloader {

    // Palette

    static final Color BG_DEEP     = new Color(38,  42,  54);
    static final Color BG_CARD     = new Color(48,  53,  68);
    static final Color BG_INPUT    = new Color(58,  64,  82);
    static final Color BG_SIDEBAR  = new Color(33,  37,  48);
    static final Color ACCENT_BLUE = new Color(90,  160, 255);
    static final Color ACCENT_CYAN = new Color(60,  210, 230);
    static final Color ACCENT_PINK = new Color(255, 110, 160);
    static final Color ACCENT_PURP = new Color(170, 120, 255);
    static final Color ACCENT_GRN  = new Color(80,  220, 150);
    static final Color ACCENT_ORG  = new Color(255, 175, 80);
    static final Color TEXT_PRI    = new Color(235, 238, 245);
    static final Color TEXT_SEC    = new Color(165, 172, 190);
    static final Color TEXT_DIM    = new Color(110, 118, 138);
    static final Color BORDER_SUB  = new Color(255, 255, 255, 22);
    static final Color CLR_SUCCESS = new Color(80,  220, 140);
    static final Color CLR_ERROR   = new Color(255, 100, 100);
    // fonts
    static final Font F_HERO  = new Font("Serif",     Font.BOLD,   52);
    static final Font F_H1    = new Font("SansSerif", Font.BOLD,   20);
    static final Font F_H2    = new Font("SansSerif", Font.BOLD,   14);
    static final Font F_BODY  = new Font("SansSerif", Font.PLAIN,  13);
    static final Font F_MONO  = new Font("Monospaced",Font.PLAIN,  12);
    static final Font F_SMALL = new Font("Monospaced",Font.PLAIN,  11);
    static final Font F_BTN   = new Font("SansSerif", Font.BOLD,   13);
    static final Font F_LABEL = new Font("SansSerif", Font.BOLD,   11);
    static final Font F_NAV   = new Font("SansSerif", Font.BOLD,   13);

    // Quality presets
    static final String[] QUALITIES = {
            "⚡  Best Available",
            "🎬  4K  (2160p)",
            "🎬  2K  (1440p)",
            "📺  Full HD (1080p)",
            "📺  HD (720p)",
            "📱  SD (480p)",
            "📱  Low (360p)",
            "🎵  Audio Only (MP3)",
            "🎵  Audio Only (FLAC)"
    };

    // VIDGATE Logo (64px) embedded as base64
    static final String LOGO_B64_64 = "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";
    static final String LOGO_B64_128 = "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";

    static Image loadLogo(String b64) {
        try {
            byte[] bytes = Base64.getDecoder().decode(b64);
            return ImageIO.read(new ByteArrayInputStream(bytes));
        } catch (Exception e) {
            return null;
        }
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ignored) {}
            new MainWindow().setVisible(true);
        });
    }

    // ══════════════════════════════════════════════════════════════════
    //  MAIN WINDOW
    // ══════════════════════════════════════════════════════════════════

    static class MainWindow extends JFrame {
        private final CardLayout cards = new CardLayout();
        private final JPanel deck = new JPanel(cards);
        private AppState state = new AppState();

        MainWindow() {
            setTitle("VIDGATE — Video Downloader");
            setSize(1280,800);
            setMinimumSize(new Dimension(900, 600));
            setLocationRelativeTo(null);
            setResizable(true);
            setExtendedState(JFrame.MAXIMIZED_BOTH);

            // Set window icon
            Image logo = loadLogo(LOGO_B64_64);
            if (logo != null) setIconImage(logo);

            deck.setBackground(BG_DEEP);
            deck.add(new SplashPage(() -> cards.show(deck, "app")), "splash");
            deck.add(new AppShell(state), "app");

            GlassPanel root = new GlassPanel(BG_DEEP, ACCENT_BLUE, 1);
            root.setLayout(new BorderLayout());
            root.add(deck);
            setContentPane(root);



        }
    }

    // Application state
    static class AppState {
        List<DownloadItem> queue = new ArrayList<>();
        String lastSavePath = System.getProperty("user.home") + File.separator + "Downloads";
        boolean downloadSubtitles = false;
        boolean embedThumbnail = true;
        int maxConcurrent = 2;
    }

    static class DownloadItem {
        String url, title, quality, language, status;
        int progress;
        Process proc;
        DownloadItem(String url, String quality, String language) {
            this.url = url; this.quality = quality; this.language = language;
            this.title = shortenUrl(url);
            this.status = "Queued";
            this.progress = 0;
        }
        static String shortenUrl(String url) {
            try {
                String u = url.replaceAll("https?://(www\\.)?","");
                return u.length() > 55 ? u.substring(0,55)+"…" : u;
            } catch (Exception e) { return url; }
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  SPLASH PAGE with VIDGATE logo
    // ══════════════════════════════════════════════════════════════════

    static class SplashPage extends JPanel {
        private float phase = 0f, alpha = 0f, btnAlpha = 0f;
        private final Image logo128;

        SplashPage(Runnable onStart) {
            setLayout(null);
            setBackground(BG_DEEP);
            logo128 = loadLogo(LOGO_B64_128);

            new Timer().scheduleAtFixedRate(new TimerTask() {
                int t = 0;
                public void run() {
                    t++;
                    phase += 0.03f;
                    alpha = Math.min(1f, t/50f);
                    if (t > 40) btnAlpha = Math.min(1f,(t-40)/35f);
                    repaint();
                }
            }, 0, 40);

            NeonButton closeBtn = new NeonButton("✕", ACCENT_PINK, 36, 28);
            closeBtn.addActionListener(e -> System.exit(0));

            NeonButton startBtn = new NeonButton("LAUNCH  →", ACCENT_CYAN, 180, 52);
            startBtn.setFont(F_BTN);
            startBtn.addActionListener(e -> onStart.run());

            addComponentListener(new ComponentAdapter() {
                public void componentResized(ComponentEvent e) {
                    Dimension s = getSize();
                    closeBtn.setBounds(s.width-52, 14, 36, 28);
                    startBtn.setBounds(s.width/2-90, s.height-110, 180, 52);
                }
            });
            closeBtn.setBounds(1008, 14, 36, 28);
            startBtn.setBounds(440, 560, 180, 52);
            add(closeBtn);
            add(startBtn);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            aa(g2);
            int w=getWidth(), h=getHeight();
            float p = (float)(Math.sin(phase)*0.5+0.5);

            g2.setPaint(new GradientPaint(0,0,BG_DEEP,w,h,new Color(15,8,40)));
            g2.fillRect(0,0,w,h);

            g2.setStroke(new BasicStroke(0.5f));
            g2.setColor(new Color(255,255,255,8));
            for (int x=0; x<w; x+=60) g2.drawLine(x,0,x,h);
            for (int y=0; y<h; y+=60) g2.drawLine(0,y,w,y);

            radialOrb(g2, w*0.12f, h*0.18f, 280, ACCENT_PURP, p*0.35f+0.10f);
            radialOrb(g2, w*0.90f, h*0.80f, 250, ACCENT_PINK, (1-p)*0.30f+0.12f);
            radialOrb(g2, w*0.55f, h*0.95f, 200, ACCENT_CYAN, p*0.25f+0.08f);
            radialOrb(g2, w*0.80f, h*0.10f, 180, ACCENT_BLUE, (1-p)*0.28f+0.10f);

            if (alpha > 0) {
                g2.setComposite(ac(alpha));

                int cx=w/2;
                // Logo sits in upper portion, text strictly below
                int logoY = h/2 - 310;  // top of logo
                int iy = logoY;

                // Draw VIDGATE logo if available, else fallback play icon
                if (logo128 != null) {
                    // Draw glow ring behind logo
                    g2.setPaint(new RadialGradientPaint(cx, iy+64f, 80,
                            new float[]{0f,0.5f,1f},
                            new Color[]{new Color(64,150,255,55), new Color(140,60,255,25), new Color(0,0,0,0)}));
                    g2.fillOval(cx-80, iy-16, 160, 160);
                    // Draw the actual logo
                    g2.setComposite(ac(alpha));
                    g2.drawImage(logo128, cx-64, iy, 128, 128, null);
                } else {
                    // Fallback icon
                    g2.setColor(new Color(255,255,255,20));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawOval(cx-38, iy-38, 76, 76);
                    g2.setPaint(new RadialGradientPaint(cx, iy+0f, 38,
                            new float[]{0f,0.6f,1f},
                            new Color[]{new Color(64,150,255,120), new Color(140,60,255,60), new Color(0,0,0,0)}));
                    g2.fillOval(cx-38, iy-38, 76, 76);
                    int[] px = {cx-12, cx+18, cx-12};
                    int[] py = {iy-16, iy, iy+16};
                    g2.setColor(new Color(255,255,255,200));
                    g2.fillPolygon(px, py, 3);
                }

                int ty = logoY +200;  // always below the 128px logo + gap
                g2.setFont(F_HERO);
                FontMetrics fm = g2.getFontMetrics();
                String t1="VID", t2="GATE", full="VIDGATE", sub="VIDEO DOWNLOADER";

                // Glow layers
                for (int i=8;i>=1;i--) {
                    float ga = 0.04f*(9-i)*p+0.01f;
                    g2.setComposite(ac(ga*alpha));
                    g2.setColor(ACCENT_BLUE);
                    g2.drawString(full, cx-fm.stringWidth(full)/2, ty);
                }

                // Render VID in blue, GATE in orange (like the logo)
                g2.setComposite(ac(alpha));
                int fullW = fm.stringWidth(full);
                int startX = cx - fullW/2;
                int vidW = fm.stringWidth(t1);
                int gateW = fm.stringWidth(t2);
                g2.setPaint(new GradientPaint(startX,0,ACCENT_BLUE,startX+vidW,0,new Color(100,180,255)));
                g2.drawString(t1, startX, ty);
                g2.setPaint(new GradientPaint(startX+vidW,0,ACCENT_ORG,startX+fullW,0,ACCENT_PINK));
                g2.drawString(t2, startX+vidW, ty);

                // Subtitle
                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                FontMetrics sfm = g2.getFontMetrics();
                g2.setColor(new Color(160,168,220,200));
                g2.drawString(sub, cx - sfm.stringWidth(sub)/2, ty+36);

                // Tagline
                g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
                g2.setColor(new Color(140,148,200,170));
                String tag = "Download videos in any language, any quality — professionally.";
                int tw = g2.getFontMetrics().stringWidth(tag);
                g2.drawString(tag, cx-tw/2, ty+62);

                // Badges
                String[] badges = {"🌐 Multi-Language", "🎬 4K Quality", "📋 Download Queue", "🎵 Audio Extract"};
                g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
                FontMetrics bfm = g2.getFontMetrics();
                int totalW = 0;
                int[] bw = new int[badges.length];
                for (int i=0;i<badges.length;i++) { bw[i]=bfm.stringWidth(badges[i])+24; totalW+=bw[i]+12; }
                int bx = cx - totalW/2;
                int by = ty+82;
                for (int i=0;i<badges.length;i++) {
                    Color bc = new Color[]{ACCENT_BLUE,ACCENT_CYAN,ACCENT_PURP,ACCENT_PINK}[i];
                    g2.setColor(new Color(bc.getRed(),bc.getGreen(),bc.getBlue(),40));
                    g2.fillRoundRect(bx,by,bw[i],26,13,13);
                    g2.setColor(new Color(bc.getRed(),bc.getGreen(),bc.getBlue(),150));
                    g2.drawRoundRect(bx,by,bw[i],26,13,13);
                    g2.setColor(new Color(200,210,255,200));
                    g2.drawString(badges[i], bx+12, by+17);
                    bx+=bw[i]+12;
                }

                // Decorative line
                g2.setStroke(new BasicStroke(1f));
                g2.setPaint(new GradientPaint(cx-180,0,new Color(0,0,0,0),cx,0,ACCENT_BLUE));
                g2.drawLine(cx-180, ty+122, cx, ty+122);
                g2.setPaint(new GradientPaint(cx,0,ACCENT_CYAN,cx+180,0,new Color(0,0,0,0)));
                g2.drawLine(cx, ty+122, cx+180, ty+122);

                g2.setComposite(ac(1f));
            }

            // Bottom-left: © 2026 VIDGATE from GATE
            g2.setFont(F_SMALL);
            g2.setComposite(ac(0.7f));
            g2.setColor(TEXT_SEC);
            g2.drawString("© 2026 VIDGATE from GATE", 16, h - 14);

            // Bottom-right: v2.0
            g2.setFont(F_SMALL);
            g2.setColor(TEXT_SEC);
            String vtwo = "v2.0";
            int vw = g2.getFontMetrics().stringWidth(vtwo);
            g2.drawString(vtwo, w - vw - 16, h - 14);
            g2.setComposite(ac(1f));
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  APP SHELL (Sidebar + Content + Status bar)
    // ══════════════════════════════════════════════════════════════════

    static class AppShell extends JPanel {
        private final CardLayout contentCards = new CardLayout();
        private final JPanel contentArea = new JPanel(contentCards);
        private final AppState state;
        private QueuePanel queuePanel;
        private AboutUsPanel aboutUsPanel;

        AppShell(AppState state) {
            this.state = state;
            setLayout(new BorderLayout());
            setBackground(BG_DEEP);

            add(buildTitleBar(), BorderLayout.NORTH);

            String[] navItems = {"⬇  Download", "📋  Queue", "⚙  Settings"};
            SidebarPanel sidebar = new SidebarPanel(navItems, idx -> {
                String[] keys = {"download","queue","settings"};
                contentCards.show(contentArea, keys[idx]);
            }, () -> contentCards.show(contentArea, "about"));

            queuePanel = new QueuePanel(state);
            aboutUsPanel = new AboutUsPanel();
            contentArea.setBackground(BG_DEEP);
            contentArea.add(new DownloadPanel(state, this), "download");
            contentArea.add(queuePanel, "queue");
            contentArea.add(new SettingsPanel(state), "settings");
            contentArea.add(aboutUsPanel, "about");

            JPanel body = new JPanel(new BorderLayout());
            body.setBackground(BG_DEEP);
            body.add(sidebar, BorderLayout.WEST);
            body.add(contentArea, BorderLayout.CENTER);
            add(body, BorderLayout.CENTER);

            // Bottom status bar
            JPanel statusBar = new JPanel(new BorderLayout());
            statusBar.setOpaque(false);
            statusBar.setBorder(BorderFactory.createEmptyBorder(4, 12, 6, 16));
            JLabel copyrightLabel = new JLabel("© 2026 VIDGATE from GATE");
            copyrightLabel.setFont(F_SMALL);
            copyrightLabel.setForeground(TEXT_DIM);
            JLabel vtwoLabel = new JLabel("v2.0");
            vtwoLabel.setFont(F_SMALL);
            vtwoLabel.setForeground(TEXT_DIM);
            statusBar.add(copyrightLabel, BorderLayout.WEST);
            statusBar.add(vtwoLabel, BorderLayout.EAST);
            add(statusBar, BorderLayout.SOUTH);
        }

        public void refreshQueue() { queuePanel.refresh(); }

        private JPanel buildTitleBar() {
            JPanel bar = new JPanel(new BorderLayout()) {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setPaint(new GradientPaint(0,0,new Color(18,10,48),getWidth(),0,BG_SIDEBAR));
                    g2.fillRect(0,0,getWidth(),getHeight());
                    g2.setColor(BORDER_SUB);
                    g2.fillRect(0,getHeight()-1,getWidth(),1);
                }
            };
            bar.setPreferredSize(new Dimension(0,52));
            bar.setOpaque(false);

            JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
            left.setOpaque(false);

            // Logo in title bar
            Image logo = loadLogo(LOGO_B64_64);
            if (logo != null) {
                JLabel logoLabel = new JLabel(new ImageIcon(logo.getScaledInstance(32, 32, Image.SCALE_SMOOTH)));
                left.add(logoLabel);
            }

            // Use HTML label so VID+GATE renders with zero gap between them
            JLabel titleFull = new JLabel(
                    "<html><span style='color:#4096FF;font-size:17px;font-weight:bold;font-family:SansSerif'>VID</span>" +
                            "<span style='color:#FFA01E;font-size:17px;font-weight:bold;font-family:SansSerif'>GATE</span>" +
                            "<span style='color:#787890;font-size:13px;font-family:SansSerif'>&nbsp;— Video Downloader</span></html>"
            );
            JLabel ver = new JLabel(" ");
            ver.setFont(F_SMALL);
            ver.setForeground(TEXT_DIM);

            left.add(titleFull);
            left.add(ver);
            bar.add(left, BorderLayout.WEST);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
            right.setOpaque(false);
            bar.add(right, BorderLayout.EAST);
            return bar;
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  SIDEBAR — About Us button anchored to bottom-left
    // ══════════════════════════════════════════════════════════════════
    static class SidebarPanel extends JPanel {
        private int selected = 0;
        private final String[] items;
        private final java.util.function.IntConsumer onSelect;

        SidebarPanel(String[] items, java.util.function.IntConsumer onSelect, Runnable onAbout) {
            this.items = items;
            this.onSelect = onSelect;
            setPreferredSize(new Dimension(185, 0));
            setBackground(BG_SIDEBAR);
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createMatteBorder(0,0,0,1, BORDER_SUB));

            // Top nav section
            JPanel navSection = new JPanel();
            navSection.setLayout(new BoxLayout(navSection, BoxLayout.Y_AXIS));
            navSection.setOpaque(false);
            navSection.add(Box.createVerticalStrut(24));

            for (int i=0;i<items.length;i++) {
                final int idx = i;
                NavItem nav = new NavItem(items[i], i==0);
                nav.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        selected = idx;
                        for (Component c : navSection.getComponents())
                            if (c instanceof NavItem) ((NavItem)c).setActive(false);
                        nav.setActive(true);
                        onSelect.accept(idx);
                    }
                });
                navSection.add(nav);
                navSection.add(Box.createVerticalStrut(4));
            }
            add(navSection, BorderLayout.NORTH);

            // Bottom: About Us button fixed at bottom-left
            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.setOpaque(false);
            bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 12, 14, 12));

            // Divider line
            JPanel divider = new JPanel() {
                @Override protected void paintComponent(Graphics g) {
                    g.setColor(new Color(255,255,255,22));
                    g.fillRect(0,0,getWidth(),1);
                }
            };
            divider.setOpaque(false);
            divider.setPreferredSize(new Dimension(0, 10));
            bottomPanel.add(divider, BorderLayout.NORTH);

            NeonButton aboutBtn = new NeonButton("ℹ  About VIDGATE", ACCENT_BLUE, 160, 36);
            aboutBtn.setFont(new Font("SansSerif", Font.BOLD, 11));
            aboutBtn.addActionListener(e -> onAbout.run());
            bottomPanel.add(aboutBtn, BorderLayout.CENTER);

            add(bottomPanel, BorderLayout.SOUTH);
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // ══════════════════════════════════════════════════════════════════════
//  ABOUT US PANEL — REDESIGNED WITH CARD-BASED LAYOUT
// ══════════════════════════════════════════════════════════════════════
    static class AboutUsPanel extends JPanel {
        AboutUsPanel() {
            setLayout(new BorderLayout());
            setBackground(BG_DEEP);
            setOpaque(false);

            JPanel inner = new JPanel();
            inner.setOpaque(false);
            inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
            inner.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));

            // Header with logo
            JPanel headerRow = new JPanel(new BorderLayout(12, 0));
            headerRow.setOpaque(false);
            headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
            Image logo = loadLogo(LOGO_B64_128);
            if (logo != null) {
                JLabel logoLbl = new JLabel(new ImageIcon(logo.getScaledInstance(72, 72, Image.SCALE_SMOOTH)));
                logoLbl.setAlignmentY(Component.TOP_ALIGNMENT);
                headerRow.add(logoLbl, BorderLayout.WEST);
            }

            JPanel titleCol = new JPanel();
            titleCol.setOpaque(false);
            titleCol.setLayout(new BoxLayout(titleCol, BoxLayout.Y_AXIS));
            titleCol.setAlignmentX(Component.LEFT_ALIGNMENT);
            titleCol.setAlignmentY(Component.TOP_ALIGNMENT);

            JLabel vidgateLbl = new JLabel(
                    "<html><span style='color:#4096FF;font-size:34px;font-weight:bold'>VID</span>" +
                            "<span style='color:#FFA01E;font-size:34px;font-weight:bold'>GATE</span></html>"
            );
            vidgateLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel subLbl = new JLabel("Video Downloader  ·  v2.0");
            subLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            subLbl.setFont(F_H2);
            subLbl.setForeground(TEXT_SEC);

            JLabel gateBrandLbl = new JLabel("A GATE Developers Product");
            gateBrandLbl.setFont(F_SMALL);
            gateBrandLbl.setForeground(TEXT_DIM);
            gateBrandLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

            titleCol.add(vidgateLbl);
            titleCol.add(Box.createVerticalStrut(4));
            titleCol.add(subLbl);
            titleCol.add(Box.createVerticalStrut(2));
            titleCol.add(gateBrandLbl);

            headerRow.add(titleCol, BorderLayout.CENTER);
            inner.add(headerRow);
            inner.add(Box.createVerticalStrut(20));

            // ═══════════════════════════════════════════════════════════════
            // ABOUT THE DEVELOPER - CARD
            // ═══════════════════════════════════════════════════════════════

            JPanel developerCard = createStyledCard();
            JPanel devCardContent = new JPanel();
            devCardContent.setOpaque(false);
            devCardContent.setLayout(new BoxLayout(devCardContent, BoxLayout.Y_AXIS));
            devCardContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            // Title
            JLabel devTitle = new JLabel("👤  About the Developer");
            devTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
            devTitle.setForeground(ACCENT_CYAN);
            devTitle.setAlignmentX(LEFT_ALIGNMENT);
            devCardContent.add(devTitle);
            devCardContent.add(Box.createVerticalStrut(14));

            // Bio text
            String bioText = "Hi, I'm Usman Bukhari, a second-semester Software Engineering student at SEECS, NUST. I'm passionate about technology and love building practical solutions that solve real world problems. This Video Downloader is one of those projects designed to be simple, efficient, and useful for everyday users.\n\n" +
                    "This app is developed under GATE, my emerging developer startup focused on creating innovative and user friendly digital tools. GATE aims to turn ideas into impactful products that make technology more accessible and meaningful.\n\n" +
                    "If you like the app, feel free to show some support on Instagram or LinkedIn,it really motivates me to keep building! And if you have any suggestions or feedback, I'd love to hear from you. You can connect with me via email, and every response will be truly appreciated.\n\n" +
                    "Thank you for using this application and being part of this journey.";

            JTextArea bioArea = new JTextArea(bioText);
            bioArea.setEditable(false);
            bioArea.setOpaque(false);
            bioArea.setForeground(TEXT_SEC);
            bioArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
            bioArea.setLineWrap(true);
            bioArea.setWrapStyleWord(true);
            bioArea.setAlignmentX(LEFT_ALIGNMENT);
            bioArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            devCardContent.add(bioArea);

            developerCard.add(devCardContent, BorderLayout.CENTER);
            inner.add(developerCard);
            inner.add(Box.createVerticalStrut(24));

            // ═══════════════════════════════════════════════════════════════
            // APP FEATURES - CARD
            // ═══════════════════════════════════════════════════════════════
            JPanel featuresCard = createStyledCard();
            JPanel featuresCardContent = new JPanel();
            featuresCardContent.setOpaque(false);
            featuresCardContent.setLayout(new BoxLayout(featuresCardContent, BoxLayout.Y_AXIS));
            featuresCardContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            // Title
            JLabel featTitle = new JLabel("✨  App Features");
            featTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
            featTitle.setForeground(ACCENT_BLUE);
            featTitle.setAlignmentX(LEFT_ALIGNMENT);
            featuresCardContent.add(featTitle);
            featuresCardContent.add(Box.createVerticalStrut(14));

            String[][] features = {
                    {"🌐 Multi-Language Audio", "Fetch and select any available audio language track from your video"},
                    {"🎬 4K / 2K / 1080p / HD", "Download in any quality from Ultra-HD down to mobile friendly SD"},
                    {"📋 Download Queue", "Queue multiple downloads and run them sequentially with progress tracking"},
                    {"🎵 Audio Extraction", "Extract audio in MP3, FLAC, or M4A from any supported video URL"},
                    {"📝 Subtitles", "Automatically download and embed subtitles in SRT format"},
                    {"🖼 Thumbnail Embedding", "Embed video thumbnail directly into the downloaded file"},
                    {"🔌 1000+ Sites", "Supports YouTube, Instagram, TikTok, Facebook, Twitter/X, and more"},
            };

            for (String[] feat : features) {
                JPanel featureRow = new JPanel(new BorderLayout(12, 0));
                featureRow.setOpaque(false);
                featureRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
                featureRow.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
                featureRow.setAlignmentX(LEFT_ALIGNMENT);

                // Feature icon + title
                JLabel featureTitleLabel = new JLabel(feat[0]);
                featureTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
                featureTitleLabel.setForeground(ACCENT_CYAN);
                featureTitleLabel.setPreferredSize(new Dimension(180, 20));

                // Feature description
                JLabel featureDescLabel = new JLabel(feat[1]);
                featureDescLabel.setFont(F_BODY);
                featureDescLabel.setForeground(TEXT_SEC);

                featureRow.add(featureTitleLabel, BorderLayout.WEST);
                featureRow.add(featureDescLabel, BorderLayout.CENTER);
                featuresCardContent.add(featureRow);
                featuresCardContent.add(Box.createVerticalStrut(2));
            }

            featuresCard.add(featuresCardContent, BorderLayout.CENTER);
            inner.add(featuresCard);
            inner.add(Box.createVerticalStrut(24));

            // ═══════════════════════════════════════════════════════════════
            // CONNECT WITH ME - CARD
            // ═══════════════════════════════════════════════════════════════
            JPanel connectCard = createStyledCard();
            JPanel connectCardContent = new JPanel();
            connectCardContent.setOpaque(false);
            connectCardContent.setLayout(new BoxLayout(connectCardContent, BoxLayout.Y_AXIS));
            connectCardContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            // Title
            JLabel connectTitle = new JLabel("🔗  Connect with Me");
            connectTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
            connectTitle.setForeground(ACCENT_PINK);
            connectTitle.setAlignmentX(LEFT_ALIGNMENT);
            connectCardContent.add(connectTitle);
            connectCardContent.add(Box.createVerticalStrut(14));

            // Connection info text
            JTextArea connectText = new JTextArea(
                    "I'd love to hear from you! Whether you have feedback, suggestions, or just want to say hello, feel free to reach out through any of the channels below."
            );
            connectText.setEditable(false);
            connectText.setOpaque(false);
            connectText.setForeground(TEXT_SEC);
            connectText.setFont(F_BODY);
            connectText.setLineWrap(true);
            connectText.setWrapStyleWord(true);
            connectText.setAlignmentX(LEFT_ALIGNMENT);
            connectText.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            connectCardContent.add(connectText);
            connectCardContent.add(Box.createVerticalStrut(14));

            // Social buttons
            JPanel socialRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
            socialRow.setOpaque(false);
            socialRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            socialRow.setAlignmentX(LEFT_ALIGNMENT);

            NeonButton instaBtn = new NeonButton("📸  Instagram", ACCENT_PINK, 160, 42);
            instaBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            instaBtn.addActionListener(e -> openUrl("https://www.instagram.com/iusmanbukhari_?igsh=dm9zZDVnajd4cmZ0"));

            NeonButton linkedBtn = new NeonButton("🔗  LinkedIn", ACCENT_BLUE, 160, 42);
            linkedBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            linkedBtn.addActionListener(e -> openUrl("https://www.linkedin.com/in/usman-bukhari-17b1443a7"));

            NeonButton emailBtn = new NeonButton("✉  Email", ACCENT_GRN, 160, 42);
            emailBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
            emailBtn.addActionListener(e -> openUrl("mailto:gatedevelopers.pk@gmail.com"));

            socialRow.add(instaBtn);
            socialRow.add(linkedBtn);
            socialRow.add(emailBtn);
            connectCardContent.add(socialRow);

            connectCard.add(connectCardContent, BorderLayout.CENTER);
            inner.add(connectCard);
            inner.add(Box.createVerticalStrut(30));

            // ═══════════════════════════════════════════════════════════════
            // ABOUT VIDGATE - CARD
            // ═══════════════════════════════════════════════════════════════
            JPanel aboutCard = createStyledCard();
            JPanel aboutCardContent = new JPanel();
            aboutCardContent.setOpaque(false);
            aboutCardContent.setLayout(new BoxLayout(aboutCardContent, BoxLayout.Y_AXIS));
            aboutCardContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

            // Title
            JLabel aboutTitle = new JLabel("ℹ  About VIDGATE");
            aboutTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
            aboutTitle.setForeground(ACCENT_GRN);
            aboutTitle.setAlignmentX(LEFT_ALIGNMENT);
            aboutCardContent.add(aboutTitle);
            aboutCardContent.add(Box.createVerticalStrut(12));

            // About text
            JTextArea aboutText = new JTextArea(
                    "VIDGATE is a professional video downloader application built with Java Swing, providing a sleek and intuitive interface for downloading videos from 1000+ supported websites.\n\n" +
                            "Powered by: GATE Developers\n" +
                            "Version: 2.0\n" +
                            "Developer: Usman Bukhari\n" +
                            "Company: GATE (Emerging Developer Startup)\n" +
                            "Year: © 2026\n\n" +
                            "This project demonstrates modern UI/UX design, advanced video processing, and professional software development practices."
            );
            aboutText.setEditable(false);
            aboutText.setOpaque(false);
            aboutText.setForeground(TEXT_SEC);
            aboutText.setFont(new Font("SansSerif", Font.PLAIN, 13));
            aboutText.setLineWrap(true);
            aboutText.setWrapStyleWord(true);
            aboutText.setAlignmentX(LEFT_ALIGNMENT);
            aboutText.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            aboutCardContent.add(aboutText);

            aboutCard.add(aboutCardContent, BorderLayout.CENTER);
            inner.add(aboutCard);
            inner.add(Box.createVerticalStrut(30));

            // Scroll pane
            JScrollPane scroll = new JScrollPane(inner);
            scroll.setBorder(null);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            add(scroll, BorderLayout.CENTER);
        }

        // ═══════════════════════════════════════════════════════════════
        // HELPER: Create styled card panel with border and background
        // ═══════════════════════════════════════════════════════════════
        private JPanel createStyledCard() {
            return new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    aa(g2);
                    int w = getWidth();
                    int h = getHeight();

                    // Card background
                    g2.setColor(BG_CARD);
                    g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);

                    // Card border
                    g2.setColor(BORDER_SUB);
                    g2.setStroke(new BasicStroke(1.0f));
                    g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
                }
            };
        }

        private void openUrl(String url) {
            try {
                Desktop.getDesktop().browse(new URI(url));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Cannot open:\n" + url);
            }
        }
    }

    static class NavItem extends JPanel {
        private boolean active;
        private float hover = 0f;
        private final String text;

        NavItem(String text, boolean active) {
            this.text = text;
            this.active = active;
            setOpaque(false);
            setMaximumSize(new Dimension(185, 46));
            setPreferredSize(new Dimension(185, 46));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { animHover(true);  }
                public void mouseExited(MouseEvent e)  { animHover(false); }
            });
        }

        void setActive(boolean a) { active=a; repaint(); }

        private void animHover(boolean in) {
            new Timer().scheduleAtFixedRate(new TimerTask() {
                public void run() {
                    hover = in ? Math.min(1f,hover+0.15f) : Math.max(0f,hover-0.15f);
                    repaint();
                    if ((in&&hover>=1f)||(!in&&hover<=0f)) cancel();
                }
            }, 0, 16);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            aa(g2);
            int w=getWidth(), h=getHeight();

            if (active) {
                g2.setPaint(new GradientPaint(0,0,new Color(64,150,255,50),w,0,new Color(0,210,240,20)));
                g2.fillRoundRect(8,2,w-16,h-4,10,10);
                g2.setColor(ACCENT_BLUE);
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(2, 8, 2, h-8);
            } else if (hover > 0) {
                g2.setColor(new Color(255,255,255,(int)(15*hover)));
                g2.fillRoundRect(8,2,w-16,h-4,10,10);
            }

            g2.setFont(F_NAV);
            g2.setColor(active ? TEXT_PRI : new Color(
                    (int)(TEXT_SEC.getRed()+(TEXT_PRI.getRed()-TEXT_SEC.getRed())*hover),
                    (int)(TEXT_SEC.getGreen()+(TEXT_PRI.getGreen()-TEXT_SEC.getGreen())*hover),
                    (int)(TEXT_SEC.getBlue()+(TEXT_PRI.getBlue()-TEXT_SEC.getBlue())*hover)));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, 22, (h+fm.getAscent()-fm.getDescent())/2);
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  DOWNLOAD PANEL
    // ══════════════════════════════════════════════════════════════════
    static class DownloadPanel extends JPanel {
        private final AppState state;
        private final AppShell shell;

        private JTextField urlField, saveField;
        private JComboBox<String> qualityBox, langBox, fmtBox;
        private JTextArea logArea;
        private JProgressBar progressBar;
        private NeonButton downloadBtn, fetchBtn, fetchLangBtn;
        private JCheckBox subsCheck, thumbCheck;
        private JLabel speedLabel, etaLabel, statusLabel;
        private Process proc;
        private float glowPhase = 0f;

        DownloadPanel(AppState state, AppShell shell) {
            this.state = state;
            this.shell = shell;
            setLayout(new BorderLayout());
            setBackground(BG_DEEP);
            setOpaque(false);

            new Timer().scheduleAtFixedRate(new TimerTask() {
                public void run() { glowPhase += 0.03f; repaint(); }
            }, 0, 60);

            buildUI();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            aa(g2);
            int w=getWidth(), h=getHeight();
            float p = (float)(Math.sin(glowPhase)*0.5+0.5);
            g2.setPaint(new GradientPaint(0,0,BG_DEEP,w,h,new Color(10,6,28)));
            g2.fillRect(0,0,w,h);
            radialOrb(g2,-60,h*0.4f,220,ACCENT_PURP,p*0.22f+0.06f);
            radialOrb(g2,w+60,h*0.6f,200,ACCENT_CYAN,(1-p)*0.18f+0.05f);
        }

        private void buildUI() {
            JScrollPane scroll = new JScrollPane(buildForm());
            scroll.setBorder(null);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            add(scroll, BorderLayout.CENTER);
        }

        private JPanel buildForm() {
            JPanel form = new JPanel();
            form.setOpaque(false);
            form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
            form.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

            // URL row
            form.add(sectionHeader("🔗  Video URL", ACCENT_CYAN));
            form.add(vgap(8));
            JPanel urlRow = new JPanel(new BorderLayout(10, 0));
            urlRow.setOpaque(false);
            urlField = inputField("Paste video URL here (YouTube, Instagram, Twitter, TikTok, Facebook…)");
            fetchBtn = new NeonButton("Fetch Info", ACCENT_BLUE, 110, 40);
            fetchBtn.setFont(F_BTN);
            fetchBtn.addActionListener(e -> fetchFormats());
            urlRow.add(urlField, BorderLayout.CENTER);
            urlRow.add(fetchBtn, BorderLayout.EAST);
            form.add(urlRow);
            form.add(vgap(6));
            form.add(infoLabel("Supports 1000+ sites — YouTube, Instagram, Twitter/X, TikTok, Facebook, and more"));
            form.add(vgap(18));

            // Quality + Language
            JPanel qlRow = new JPanel(new GridLayout(1, 2, 16, 0));
            qlRow.setOpaque(false);
            JPanel qualCol = new JPanel(new BorderLayout(0,6));
            qualCol.setOpaque(false);
            qualCol.add(sectionHeader("📺  Quality", ACCENT_PINK), BorderLayout.NORTH);
            qualityBox = styledCombo(QUALITIES);
            qualCol.add(qualityBox, BorderLayout.CENTER);
            JPanel langCol = new JPanel(new BorderLayout(0, 6));
            langCol.setOpaque(false);
            JPanel langHeader = new JPanel(new BorderLayout(8,0));
            langHeader.setOpaque(false);
            langHeader.add(sectionHeader("🌐  Audio Language / Track", ACCENT_PURP), BorderLayout.CENTER);
            fetchLangBtn = new NeonButton("↻", ACCENT_PURP, 30, 26);
            fetchLangBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
            fetchLangBtn.setToolTipText("Refresh available languages from URL");
            fetchLangBtn.addActionListener(e -> fetchLanguages());
            langHeader.add(fetchLangBtn, BorderLayout.EAST);
            langCol.add(langHeader, BorderLayout.NORTH);
            langBox = styledCombo(new String[]{"🔄  Auto (Default Language)"});
            langCol.add(langBox, BorderLayout.CENTER);
            qlRow.add(qualCol);
            qlRow.add(langCol);
            form.add(qlRow);
            form.add(vgap(8));
            form.add(infoLabel("↻ Click refresh to load all available audio languages from the video"));
            form.add(vgap(18));

            // Output format
            form.add(sectionHeader("🎞  Output Format", ACCENT_GRN));
            form.add(vgap(8));
            fmtBox = styledCombo(new String[]{
                    "📦  MP4  (H.264 — Universal)",
                    "📦  MP4  (H.265/HEVC — Smaller file)",
                    "📦  MKV  (Lossless container)",
                    "📦  WebM (VP9)",
                    "🎵  MP3  (Audio only)",
                    "🎵  FLAC (Lossless audio)",
                    "🎵  M4A  (AAC audio)"
            });
            form.add(fmtBox);
            form.add(vgap(18));

            // Options
            form.add(sectionHeader("⚙  Options", ACCENT_ORG));
            form.add(vgap(8));
            JPanel optRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
            optRow.setOpaque(false);
            subsCheck = styledCheck("Download Subtitles", state.downloadSubtitles);
            thumbCheck = styledCheck("Embed Thumbnail", state.embedThumbnail);
            JCheckBox playlistCheck = styledCheck("Download Playlist", false);
            optRow.add(subsCheck);
            optRow.add(thumbCheck);
            optRow.add(playlistCheck);
            form.add(optRow);
            form.add(vgap(18));

            // Save path
            form.add(sectionHeader("📁  Save To", ACCENT_GRN));
            form.add(vgap(8));
            JPanel pathRow = new JPanel(new BorderLayout(10,0));
            pathRow.setOpaque(false);
            saveField = inputField(state.lastSavePath);
            saveField.setText(state.lastSavePath);
            NeonButton browse = new NeonButton("Browse", ACCENT_ORG, 90, 40);
            browse.setFont(F_BTN);
            browse.addActionListener(e -> browse());
            pathRow.add(saveField, BorderLayout.CENTER);
            pathRow.add(browse, BorderLayout.EAST);
            form.add(pathRow);
            form.add(vgap(20));

            // Progress area
            JPanel progHeader = new JPanel(new BorderLayout());
            progHeader.setOpaque(false);
            statusLabel = new JLabel("Ready");
            statusLabel.setFont(F_LABEL);
            statusLabel.setForeground(TEXT_SEC);
            JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.RIGHT,16,0));
            statsRow.setOpaque(false);
            speedLabel = new JLabel("");
            speedLabel.setFont(F_MONO);
            speedLabel.setForeground(ACCENT_CYAN);
            etaLabel = new JLabel("");
            etaLabel.setFont(F_MONO);
            etaLabel.setForeground(ACCENT_ORG);
            statsRow.add(speedLabel);
            statsRow.add(etaLabel);
            progHeader.add(statusLabel, BorderLayout.WEST);
            progHeader.add(statsRow, BorderLayout.EAST);
            form.add(progHeader);
            form.add(vgap(6));
            progressBar = new JProgressBar(0,100);
            progressBar.setStringPainted(false);
            progressBar.setForeground(ACCENT_BLUE);
            progressBar.setBackground(new Color(20,24,50));
            progressBar.setBorder(null);
            progressBar.setPreferredSize(new Dimension(0,6));
            progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
            form.add(progressBar);
            form.add(vgap(12));

            logArea = new JTextArea(8, 40);
            logArea.setEditable(false);
            logArea.setBackground(new Color(8,10,22));
            logArea.setForeground(ACCENT_GRN);
            logArea.setFont(F_MONO);
            logArea.setLineWrap(true);
            logArea.setWrapStyleWord(true);
            logArea.setBorder(BorderFactory.createEmptyBorder(10,14,10,14));
            logArea.setText("[ Ready — Paste a URL and click DOWNLOAD ]\n");
            JScrollPane logScroll = new JScrollPane(logArea);
            logScroll.setBorder(BorderFactory.createLineBorder(BORDER_SUB, 1, true));
            logScroll.setBackground(BG_CARD);
            logScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
            logScroll.setPreferredSize(new Dimension(0, 170));
            form.add(logScroll);
            form.add(vgap(14));

            // Action buttons
            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
            btnRow.setOpaque(false);
            NeonButton cancelBtn = new NeonButton("✕  Cancel", ACCENT_ORG, 120, 44);
            cancelBtn.addActionListener(e -> cancel());
            NeonButton addQueueBtn = new NeonButton("+ Queue", ACCENT_PURP, 110, 44);
            addQueueBtn.addActionListener(e -> addToQueue());
            downloadBtn = new NeonButton("⬇  DOWNLOAD", ACCENT_BLUE, 180, 44);
            downloadBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
            downloadBtn.addActionListener(e -> startDownload());
            btnRow.add(cancelBtn);
            btnRow.add(addQueueBtn);
            btnRow.add(downloadBtn);
            form.add(btnRow);
            return form;
        }

        private void fetchFormats() {
            String url = urlField.getText().trim();
            if (url.isEmpty() || !url.startsWith("http")) { showErr("Please paste a valid URL first."); return; }
            fetchBtn.setEnabled(false); fetchBtn.setText("Fetching…");
            statusLabel.setText("Fetching video info…");
            log("🔍  Fetching available formats and languages…");
            new Thread(() -> {
                try {
                    ProcessBuilder pb = new ProcessBuilder("yt-dlp","--list-formats","--no-playlist",url);
                    pb.redirectErrorStream(true);
                    Process p = pb.start();
                    BufferedReader rd = new BufferedReader(new InputStreamReader(p.getInputStream()));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line=rd.readLine())!=null) sb.append(line).append("\n");
                    p.waitFor();
                    final String formats = sb.toString();
                    SwingUtilities.invokeLater(() -> { log(formats); statusLabel.setText("Formats loaded"); });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> { log("❌  "+ex.getMessage()); statusLabel.setText("Error fetching formats"); });
                } finally {
                    SwingUtilities.invokeLater(() -> { fetchBtn.setEnabled(true); fetchBtn.setText("Fetch Info"); });
                }
            }).start();
            fetchLanguages();
        }

        private void fetchLanguages() {
            String url = urlField.getText().trim();
            if (url.isEmpty() || !url.startsWith("http")) return;
            fetchLangBtn.setEnabled(false);
            log("🌐  Fetching all available audio languages... (may take a few seconds)");
            new Thread(() -> {
                List<String> langItems = new ArrayList<>();
                langItems.add("🔄  Auto (Default Language)");
                Map<String,String> codeToDisplay = new LinkedHashMap<>();
                try {
                    ProcessBuilder pb = new ProcessBuilder("yt-dlp","--no-playlist","-j",url);
                    pb.redirectErrorStream(true);
                    Process p = pb.start();
                    BufferedReader rd = new BufferedReader(new InputStreamReader(p.getInputStream()));
                    String jsonLine = rd.readLine();
                    p.waitFor();
                    if (jsonLine==null||jsonLine.isEmpty()) {
                        SwingUtilities.invokeLater(() -> { log("⚠️  Could not retrieve video information."); fetchLangBtn.setEnabled(true); });
                        return;
                    }
                    int formatsStart = jsonLine.indexOf("\"formats\":[");
                    if (formatsStart==-1) {
                        SwingUtilities.invokeLater(() -> { log("⚠️  No format information found."); fetchLangBtn.setEnabled(true); });
                        return;
                    }
                    int bracketDepth=0, formatsEnd=formatsStart;
                    for (int i=formatsStart;i<jsonLine.length();i++) {
                        char c=jsonLine.charAt(i);
                        if (c=='[') bracketDepth++;
                        else if (c==']') { bracketDepth--; if (bracketDepth==0) { formatsEnd=i; break; } }
                    }
                    String formatsArray = jsonLine.substring(formatsStart+10,formatsEnd+1);
                    List<String> formatObjects = new ArrayList<>();
                    int braceDepth=0, lastStart=0;
                    for (int i=0;i<formatsArray.length();i++) {
                        char c=formatsArray.charAt(i);
                        if (c=='{') braceDepth++;
                        else if (c=='}') { braceDepth--; if (braceDepth==0) { formatObjects.add(formatsArray.substring(lastStart,i+1)); lastStart=i+1; } }
                    }
                    for (String fmtObj:formatObjects) {
                        String vcodec=extractJsonString(fmtObj,"vcodec");
                        if (vcodec==null||!"none".equals(vcodec)) continue;
                        String langCode=extractJsonString(fmtObj,"language");
                        if (langCode==null||langCode.isEmpty()||langCode.equalsIgnoreCase("und")||langCode.equalsIgnoreCase("null")) langCode="??";
                        String normalized=normalizeLanguage(langCode);
                        if (normalized==null) normalized=langCode.toLowerCase();
                        if (codeToDisplay.containsKey(normalized)) continue;
                        String displayName="??".equals(normalized)?"Unknown Language":friendlyName(normalized);
                        codeToDisplay.put(normalized,displayName);
                    }
                    for (Map.Entry<String,String> entry:codeToDisplay.entrySet()) {
                        String code=entry.getKey(), name=entry.getValue();
                        langItems.add("🌐  "+name+"  "+("??".equals(code)?"(auto)":"("+code+")"));
                    }
                    final int found=codeToDisplay.size();
                    SwingUtilities.invokeLater(() -> {
                        langBox.removeAllItems();
                        for (String item:langItems) langBox.addItem(item);
                        if (found==0) log("ℹ️  No separate audio language tracks found.");
                        else log("✅  Found "+found+" distinct audio language(s): "+String.join(", ",codeToDisplay.keySet()));
                        fetchLangBtn.setEnabled(true);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> { log("⚠️  Could not fetch languages: "+ex.getMessage()); fetchLangBtn.setEnabled(true); });
                }
            }).start();
        }

        private String extractJsonString(String json, String key) {
            String search="\""+key+"\":\"";
            int start=json.indexOf(search);
            if (start==-1) return null;
            start+=search.length();
            int end=json.indexOf("\"",start);
            if (end==-1) return null;
            return json.substring(start,end);
        }

        private String normalizeLanguage(String lang) {
            if (lang==null||lang.isEmpty()) return null;
            int dash=lang.indexOf('-');
            if (dash>0) return lang.substring(0,dash).toLowerCase();
            int underscore=lang.indexOf('_');
            if (underscore>0) return lang.substring(0,underscore).toLowerCase();
            return lang.toLowerCase();
        }

        private static String friendlyName(String code) {
            Map<String,String> names=new LinkedHashMap<>();
            names.put("en","English");    names.put("hi","Hindi");
            names.put("ar","Arabic");     names.put("fr","French");
            names.put("de","German");     names.put("es","Spanish");
            names.put("pt","Portuguese"); names.put("ru","Russian");
            names.put("ja","Japanese");   names.put("ko","Korean");
            names.put("zh","Chinese");    names.put("it","Italian");
            names.put("tr","Turkish");    names.put("nl","Dutch");
            names.put("pl","Polish");     names.put("ur","Urdu");
            names.put("fa","Persian");    names.put("bn","Bengali");
            names.put("ta","Tamil");      names.put("te","Telugu");
            names.put("ml","Malayalam");  names.put("mr","Marathi");
            names.put("gu","Gujarati");   names.put("pa","Punjabi");
            names.put("vi","Vietnamese"); names.put("th","Thai");
            names.put("id","Indonesian"); names.put("ms","Malay");
            return names.getOrDefault(code,code.toUpperCase());
        }

        private String[] buildCmd(String url) {
            String qual=(String)qualityBox.getSelectedItem();
            String lang=(String)langBox.getSelectedItem();
            String fmt=(String)fmtBox.getSelectedItem();
            String output=saveField.getText().trim()+File.separator+"%(title)s.%(ext)s";
            List<String> cmd=new ArrayList<>();
            cmd.add("yt-dlp");
            String langCode=null;
            if (lang!=null&&!lang.contains("Auto")&&!lang.contains("Unknown")) {
                java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\(([a-zA-Z]{2,8})\\)").matcher(lang);
                if (m.find()) langCode=m.group(1).toLowerCase();
            }
            if (langCode!=null) { cmd.add("-S"); cmd.add("lang:"+langCode); }
            boolean isAudioOnly=qual!=null&&(qual.contains("Audio Only")||fmt.contains("MP3")||fmt.contains("FLAC")||fmt.contains("M4A"));
            if (isAudioOnly) {
                String audioFmt=fmt.contains("FLAC")?"flac":fmt.contains("M4A")?"m4a":"mp3";
                if (langCode!=null) { cmd.add("-f"); cmd.add("bestaudio[language^="+langCode+"]/bestaudio"); }
                cmd.add("-x"); cmd.add("--audio-format"); cmd.add(audioFmt);
                cmd.add("--audio-quality"); cmd.add("0");
            } else {
                int h=heightOf(qual);
                String container=fmt.contains("MKV")?"mkv":fmt.contains("WebM")?"webm":"mp4";
                String audioSel=langCode!=null?"bestaudio[language^="+langCode+"]/bestaudio":
                        (fmt.contains("MP4")||fmt.contains("H.264"))?"bestaudio[ext=m4a]/bestaudio":"bestaudio";
                String videoFmt;
                if (h>0) {
                    if (fmt.contains("H.265"))
                        videoFmt=String.format("bestvideo[height<=%d][vcodec~='hev']+%s/bestvideo[height<=%d]+%s/best[height<=%d]",h,audioSel,h,audioSel,h);
                    else
                        videoFmt=String.format("bestvideo[height<=%d][ext=mp4]+%s/bestvideo[height<=%d]+%s/best[height<=%d]",h,audioSel,h,audioSel,h);
                } else {
                    videoFmt="bestvideo[ext=mp4]+"+audioSel+"/bestvideo+"+audioSel+"/best";
                }
                cmd.add("-f"); cmd.add(videoFmt);
                cmd.add("--merge-output-format"); cmd.add(container);
                cmd.add("--add-metadata");
                if (thumbCheck.isSelected()) cmd.add("--embed-thumbnail");
                if (langCode!=null) { cmd.add("--sub-lang"); cmd.add(langCode+".*,en.*"); }
            }
            if (subsCheck.isSelected()) { cmd.add("--write-subs"); cmd.add("--write-auto-subs"); cmd.add("--convert-subs"); cmd.add("srt"); }
            cmd.add("--no-playlist"); cmd.add("--newline"); cmd.add("-o"); cmd.add(output); cmd.add(url);
            return cmd.toArray(new String[0]);
        }

        private int heightOf(String label) {
            if (label==null) return 0;
            if (label.contains("2160")) return 2160;
            if (label.contains("1440")) return 1440;
            if (label.contains("1080")) return 1080;
            if (label.contains("720"))  return 720;
            if (label.contains("480"))  return 480;
            if (label.contains("360"))  return 360;
            return 0;
        }

        private void startDownload() {
            String url=urlField.getText().trim();
            if (!validateUrl(url)) return;
            state.lastSavePath=saveField.getText().trim();
            downloadBtn.setEnabled(false); progressBar.setValue(0);
            progressBar.setForeground(ACCENT_BLUE);
            statusLabel.setText("Downloading…"); speedLabel.setText(""); etaLabel.setText(""); logArea.setText("");
            String[] cmd=buildCmd(url);
            log("▶  "+String.join(" ",cmd));
            log("─".repeat(60));
            new Thread(() -> runProcess(cmd)).start();
        }

        private void addToQueue() {
            String url=urlField.getText().trim();
            if (!validateUrl(url)) return;
            String qual=(String)qualityBox.getSelectedItem();
            String lang=(String)langBox.getSelectedItem();
            state.queue.add(new DownloadItem(url,qual,lang));
            shell.refreshQueue();
            log("✅  Added to queue: "+DownloadItem.shortenUrl(url));
            JOptionPane.showMessageDialog(this,"Added to download queue!\nSwitch to Queue tab to manage downloads.","Added to Queue",JOptionPane.INFORMATION_MESSAGE);
        }

        private boolean validateUrl(String url) {
            if (url.isEmpty()||!url.startsWith("http")) { showErr("Please paste a valid video URL (must start with http/https)."); return false; }
            if (saveField.getText().trim().isEmpty()) { showErr("Please select a save folder."); return false; }
            return true;
        }

        private void runProcess(String[] cmd) {
            try {
                ProcessBuilder pb=new ProcessBuilder(cmd); pb.redirectErrorStream(true);
                proc=pb.start();
                BufferedReader rd=new BufferedReader(new InputStreamReader(proc.getInputStream()));
                String line;
                while ((line=rd.readLine())!=null) {
                    final String ln=line;
                    if (ln.matches(".*\\d+\\.\\d+%.*")) {
                        try {
                            String pct=ln.replaceAll(".*?(\\d+\\.\\d+)%.*","$1");
                            int val=(int)Double.parseDouble(pct);
                            String spd="",eta="";
                            java.util.regex.Matcher ms=java.util.regex.Pattern.compile("at\\s+([\\d.]+[KMG]iB/s)").matcher(ln);
                            java.util.regex.Matcher me=java.util.regex.Pattern.compile("ETA\\s+([\\d:]+)").matcher(ln);
                            if (ms.find()) spd=ms.group(1);
                            if (me.find()) eta="ETA "+me.group(1);
                            final String fspd=spd,feta=eta;
                            SwingUtilities.invokeLater(() -> { progressBar.setValue(val); statusLabel.setText("Downloading  "+val+"%"); speedLabel.setText(fspd); etaLabel.setText(feta); });
                        } catch (Exception ignored) {}
                    }
                    SwingUtilities.invokeLater(() -> log(ln));
                }
                int exit=proc.waitFor();
                SwingUtilities.invokeLater(() -> {
                    if (exit==0) {
                        progressBar.setValue(100); progressBar.setForeground(CLR_SUCCESS);
                        statusLabel.setText("✓ Complete!"); speedLabel.setText(""); etaLabel.setText("");
                        log("\n✅  Done! Saved to: "+saveField.getText());
                        JOptionPane.showMessageDialog(this,"✅  Download complete!\n\nSaved to:\n"+saveField.getText(),"Download Complete",JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        progressBar.setForeground(CLR_ERROR); statusLabel.setText("✗  Failed (exit "+exit+")");
                        log("\n❌  Failed. Check log above.");
                        log("  → Update yt-dlp?  pip install -U yt-dlp");
                        log("  → FFmpeg missing?  winget install ffmpeg");
                    }
                    downloadBtn.setEnabled(true); proc=null;
                });
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> {
                    log("\n❌  Cannot launch yt-dlp: "+ex.getMessage());
                    log("  → Install:  pip install yt-dlp");
                    showErr("yt-dlp not found!\n\nRun:  pip install yt-dlp\nThen restart the application.");
                    downloadBtn.setEnabled(true); statusLabel.setText("Error — yt-dlp not found");
                });
            } catch (InterruptedException ignored) {}
        }

        private void cancel() {
            if (proc!=null) { proc.destroyForcibly(); log("\n⛔  Cancelled."); statusLabel.setText("Cancelled"); downloadBtn.setEnabled(true); proc=null; }
        }

        private void browse() {
            JFileChooser fc=new JFileChooser(saveField.getText());
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            if (fc.showOpenDialog(this)==JFileChooser.APPROVE_OPTION) saveField.setText(fc.getSelectedFile().getAbsolutePath());
        }

        private void log(String msg) { logArea.append(msg+"\n"); logArea.setCaretPosition(logArea.getDocument().getLength()); }
        private void showErr(String msg) { JOptionPane.showMessageDialog(this,msg,"Error",JOptionPane.ERROR_MESSAGE); }

        private JLabel sectionHeader(String text, Color color) {
            JLabel l=new JLabel(text); l.setFont(F_H2); l.setForeground(color); l.setAlignmentX(LEFT_ALIGNMENT); return l;
        }
        private JLabel infoLabel(String text) {
            JLabel l=new JLabel(text); l.setFont(new Font("SansSerif",Font.PLAIN,11)); l.setForeground(TEXT_DIM); l.setAlignmentX(LEFT_ALIGNMENT); return l;
        }
        private JTextField inputField(String placeholder) {
            JTextField f=new JTextField() {
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2=(Graphics2D)g; aa(g2);
                    g2.setColor(BG_INPUT); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                    g2.setColor(BORDER_SUB); g2.drawRoundRect(0,0,getWidth(),getHeight(),10,10);
                    super.paintComponent(g);
                }
            };
            f.setText(placeholder); f.setFont(F_MONO); f.setForeground(TEXT_DIM); f.setCaretColor(ACCENT_CYAN);
            f.setBackground(BG_INPUT); f.setOpaque(false); f.setBorder(BorderFactory.createEmptyBorder(10,12,10,12));
            String ph=placeholder;
            f.addFocusListener(new FocusAdapter() {
                public void focusGained(FocusEvent e) { if (f.getText().equals(ph)) { f.setText(""); f.setForeground(TEXT_PRI); } }
                public void focusLost(FocusEvent e) { if (f.getText().isEmpty()) { f.setText(ph); f.setForeground(TEXT_DIM); } }
            });
            return f;
        }
        private JComboBox<String> styledCombo(String[] items) {
            JComboBox<String> box=new JComboBox<>(items); box.setFont(F_BODY); box.setForeground(TEXT_PRI); box.setBackground(BG_INPUT);
            box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_SUB,1,true),BorderFactory.createEmptyBorder(4,8,4,8)));
            box.setPreferredSize(new Dimension(0,42)); box.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
            box.setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list,Object val,int idx,boolean sel,boolean focus) {
                    super.getListCellRendererComponent(list,val,idx,sel,focus);
                    setBackground(sel?new Color(30,40,90):BG_INPUT); setForeground(sel?ACCENT_CYAN:TEXT_PRI);
                    setBorder(BorderFactory.createEmptyBorder(8,14,8,14)); setFont(F_BODY); return this;
                }
            });
            return box;
        }
        private JCheckBox styledCheck(String text, boolean def) {
            JCheckBox cb=new JCheckBox(text,def); cb.setFont(F_BODY); cb.setForeground(TEXT_SEC); cb.setOpaque(false); cb.setFocusPainted(false); return cb;
        }
        private Component vgap(int h) { return Box.createVerticalStrut(h); }
    }

    // ══════════════════════════════════════════════════════════════════
    //  QUEUE PANEL
    // ══════════════════════════════════════════════════════════════════
    static class QueuePanel extends JPanel {
        private final AppState state;
        private final DefaultTableModel tableModel;
        private final JTable table;

        QueuePanel(AppState state) {
            this.state = state;
            setLayout(new BorderLayout(0,0));
            setBackground(BG_DEEP);
            setOpaque(false);

            JPanel header=new JPanel(new BorderLayout(16,0));
            header.setOpaque(false);
            header.setBorder(BorderFactory.createEmptyBorder(20,24,14,24));
            JLabel title=new JLabel("Download Queue");
            title.setFont(F_H1); title.setForeground(TEXT_PRI);
            NeonButton clearBtn=new NeonButton("Clear All",ACCENT_ORG,100,34);
            clearBtn.addActionListener(e->{ state.queue.clear(); refresh(); });
            header.add(title,BorderLayout.WEST); header.add(clearBtn,BorderLayout.EAST);
            add(header,BorderLayout.NORTH);

            String[] cols={"URL / Title","Quality","Language","Status","Progress"};
            tableModel=new DefaultTableModel(cols,0) {
                @Override public boolean isCellEditable(int r,int c){return false;}
                @Override public Class<?> getColumnClass(int c){return c==4?Integer.class:String.class;}
            };
            table=new JTable(tableModel);
            table.setBackground(BG_CARD); table.setForeground(TEXT_PRI); table.setFont(F_BODY);
            table.setRowHeight(38); table.setShowGrid(false); table.setIntercellSpacing(new Dimension(0,2));
            table.getTableHeader().setBackground(BG_SIDEBAR); table.getTableHeader().setForeground(TEXT_SEC);
            table.getTableHeader().setFont(F_LABEL); table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER_SUB));
            table.setSelectionBackground(new Color(40,60,120)); table.setSelectionForeground(TEXT_PRI);
            table.getColumnModel().getColumn(4).setCellRenderer(new TableCellRenderer() {
                JProgressBar pb=new JProgressBar(0,100);
                { pb.setStringPainted(true); pb.setForeground(ACCENT_BLUE); pb.setBackground(BG_INPUT); pb.setBorderPainted(false); }
                public Component getTableCellRendererComponent(JTable t,Object val,boolean sel,boolean foc,int r,int c) {
                    int v=val instanceof Integer?(Integer)val:0; pb.setValue(v); pb.setString(v+"%");
                    String status=(String)tableModel.getValueAt(r,3);
                    pb.setForeground("Complete".equals(status)?CLR_SUCCESS:"Failed".equals(status)?CLR_ERROR:ACCENT_BLUE);
                    return pb;
                }
            });
            table.setColumnSelectionAllowed(false);
            table.getColumnModel().getColumn(0).setPreferredWidth(300);
            table.getColumnModel().getColumn(4).setPreferredWidth(120);

            JScrollPane scroll=new JScrollPane(table);
            scroll.setBackground(BG_CARD); scroll.getViewport().setBackground(BG_CARD);
            scroll.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BORDER_SUB));
            add(scroll,BorderLayout.CENTER);

            JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,12,10));
            actions.setBackground(BG_SIDEBAR);
            actions.setBorder(BorderFactory.createMatteBorder(1,0,0,0,BORDER_SUB));
            NeonButton removeBtn=new NeonButton("Remove Selected",ACCENT_PINK,150,36);
            removeBtn.addActionListener(e->{ int r=table.getSelectedRow(); if (r>=0&&r<state.queue.size()) { state.queue.remove(r); refresh(); } });
            NeonButton startAllBtn=new NeonButton("▶  Start All",ACCENT_GRN,120,36);
            startAllBtn.addActionListener(e->startQueue());
            actions.add(removeBtn); actions.add(startAllBtn);
            add(actions,BorderLayout.SOUTH);
        }

        void refresh() {
            tableModel.setRowCount(0);
            for (DownloadItem item:state.queue)
                tableModel.addRow(new Object[]{item.title,item.quality,item.language,item.status,item.progress});
        }

        private void startQueue() {
            if (state.queue.isEmpty()) { JOptionPane.showMessageDialog(this,"Queue is empty. Add downloads from the Download tab.","Queue Empty",JOptionPane.INFORMATION_MESSAGE); return; }
            new Thread(() -> {
                for (int i=0;i<state.queue.size();i++) {
                    DownloadItem item=state.queue.get(i);
                    if (!"Queued".equals(item.status)) continue;
                    item.status="Downloading";
                    final int row=i;
                    SwingUtilities.invokeLater(() -> { if (row<tableModel.getRowCount()) tableModel.setValueAt("Downloading",row,3); });
                    List<String> cmdList=new ArrayList<>();
                    cmdList.add("yt-dlp");
                    String langCode=null;
                    if (item.language!=null&&!item.language.contains("Auto")&&!item.language.contains("Unknown")) {
                        java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\(([a-zA-Z]{2,8})\\)").matcher(item.language);
                        if (m.find()) langCode=m.group(1).toLowerCase();
                    }
                    if (langCode!=null) {
                        cmdList.add("-S"); cmdList.add("lang:"+langCode);
                        String audioSel="bestaudio[language^="+langCode+"]/bestaudio";
                        cmdList.add("-f"); cmdList.add("bestvideo[ext=mp4]+"+audioSel+"/bestvideo+"+audioSel+"/best");
                    } else {
                        cmdList.add("-f"); cmdList.add("bestvideo[ext=mp4]+bestaudio[ext=m4a]/bestvideo+bestaudio/best");
                    }
                    String output=state.lastSavePath+File.separator+"%(title)s.%(ext)s";
                    cmdList.add("--merge-output-format"); cmdList.add("mp4");
                    cmdList.add("--no-playlist"); cmdList.add("--newline");
                    cmdList.add("-o"); cmdList.add(output); cmdList.add(item.url);
                    String[] cmd=cmdList.toArray(new String[0]);
                    try {
                        ProcessBuilder pb=new ProcessBuilder(cmd); pb.redirectErrorStream(true);
                        item.proc=pb.start();
                        BufferedReader rd=new BufferedReader(new InputStreamReader(item.proc.getInputStream()));
                        String line;
                        while ((line=rd.readLine())!=null) {
                            if (line.matches(".*\\d+\\.\\d+%.*")) {
                                try {
                                    String pct=line.replaceAll(".*?(\\d+\\.\\d+)%.*","$1");
                                    int val=(int)Double.parseDouble(pct);
                                    item.progress=val;
                                    final int fval=val;
                                    SwingUtilities.invokeLater(() -> { if (row<tableModel.getRowCount()) tableModel.setValueAt(fval,row,4); });
                                } catch (Exception ignored) {}
                            }
                        }
                        int exit=item.proc.waitFor();
                        item.status=exit==0?"Complete":"Failed"; item.progress=exit==0?100:item.progress;
                        SwingUtilities.invokeLater(() -> { if (row<tableModel.getRowCount()) { tableModel.setValueAt(item.status,row,3); tableModel.setValueAt(item.progress,row,4); } });
                    } catch (Exception ex) {
                        item.status="Error";
                        SwingUtilities.invokeLater(() -> { if (row<tableModel.getRowCount()) tableModel.setValueAt("Error",row,3); });
                    }
                }
            }).start();
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  SETTINGS PANEL
    // ══════════════════════════════════════════════════════════════════
    static class SettingsPanel extends JPanel {
        SettingsPanel(AppState state) {
            setLayout(new BorderLayout()); setBackground(BG_DEEP); setOpaque(false);
            JPanel form=new JPanel(); form.setOpaque(false);
            form.setLayout(new BoxLayout(form,BoxLayout.Y_AXIS));
            form.setBorder(BorderFactory.createEmptyBorder(28,30,28,30));

            JLabel title=new JLabel("Settings"); title.setFont(F_H1); title.setForeground(TEXT_PRI); title.setAlignmentX(LEFT_ALIGNMENT);
            form.add(title); form.add(Box.createVerticalStrut(24));

            form.add(settingLabel("Default Save Folder"));
            JTextField pathField=new JTextField(state.lastSavePath);
            styleSettingField(pathField);
            NeonButton browse=new NeonButton("Browse",ACCENT_ORG,90,38);
            browse.addActionListener(e -> {
                JFileChooser fc=new JFileChooser(pathField.getText());
                fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                if (fc.showOpenDialog(null)==JFileChooser.APPROVE_OPTION) { state.lastSavePath=fc.getSelectedFile().getAbsolutePath(); pathField.setText(state.lastSavePath); }
            });
            JPanel pathRow=new JPanel(new BorderLayout(10,0)); pathRow.setOpaque(false); pathRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
            pathRow.add(pathField,BorderLayout.CENTER); pathRow.add(browse,BorderLayout.EAST);
            form.add(pathRow); form.add(Box.createVerticalStrut(20));

            form.add(settingLabel("Max Concurrent Downloads"));
            SpinnerNumberModel spinModel=new SpinnerNumberModel(state.maxConcurrent,1,5,1);
            JSpinner spinner=new JSpinner(spinModel);
            spinner.setFont(F_BODY);
            spinner.getEditor().getComponent(0).setBackground(BG_INPUT);
            ((JSpinner.DefaultEditor)spinner.getEditor()).getTextField().setForeground(TEXT_PRI);
            spinner.setMaximumSize(new Dimension(80,38));
            spinner.addChangeListener(e->state.maxConcurrent=(int)spinModel.getValue());
            form.add(spinner); form.add(Box.createVerticalStrut(20));

            form.add(settingLabel("Default Options"));
            JCheckBox subsDefault=new JCheckBox("Download Subtitles by default",state.downloadSubtitles);
            styleCheck(subsDefault); subsDefault.addItemListener(e->state.downloadSubtitles=subsDefault.isSelected());
            JCheckBox thumbDefault=new JCheckBox("Embed thumbnail by default",state.embedThumbnail);
            styleCheck(thumbDefault); thumbDefault.addItemListener(e->state.embedThumbnail=thumbDefault.isSelected());
            form.add(subsDefault); form.add(Box.createVerticalStrut(8)); form.add(thumbDefault); form.add(Box.createVerticalStrut(28));

            form.add(settingLabel("System Check")); form.add(Box.createVerticalStrut(10));
            JTextArea depLog=new JTextArea(5,40); depLog.setEditable(false);
            depLog.setBackground(new Color(8,10,22)); depLog.setForeground(ACCENT_GRN); depLog.setFont(F_MONO);
            depLog.setBorder(BorderFactory.createEmptyBorder(10,14,10,14));
            JScrollPane depScroll=new JScrollPane(depLog); depScroll.setBorder(BorderFactory.createLineBorder(BORDER_SUB));
            depScroll.setMaximumSize(new Dimension(Integer.MAX_VALUE,120));
            form.add(depScroll); form.add(Box.createVerticalStrut(10));

            NeonButton checkBtn=new NeonButton("Check Dependencies",ACCENT_BLUE,200,40);
            checkBtn.setAlignmentX(LEFT_ALIGNMENT);
            checkBtn.addActionListener(e -> {
                depLog.setText("");
                new Thread(() -> { checkDep(depLog,"yt-dlp","--version"); checkDep(depLog,"ffmpeg","-version"); checkDep(depLog,"python","--version"); }).start();
            });
            form.add(checkBtn); form.add(Box.createVerticalStrut(30));

            form.add(settingLabel("About"));
            JLabel about=new JLabel("<html><font color='#7880AF'>VIDGATE — Video Downloader<br>© 2026 · Usman Bukhari · GATE<br>Built on yt-dlp + FFmpeg · v2.0</font></html>");
            about.setFont(F_BODY); about.setAlignmentX(LEFT_ALIGNMENT);
            form.add(about);

            JScrollPane scroll=new JScrollPane(form); scroll.setBorder(null); scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
            add(scroll);
        }

        private void checkDep(JTextArea log,String cmd,String arg) {
            try {
                Process p=new ProcessBuilder(cmd,arg).redirectErrorStream(true).start();
                BufferedReader rd=new BufferedReader(new InputStreamReader(p.getInputStream()));
                String ver=rd.readLine(); p.waitFor();
                SwingUtilities.invokeLater(()->log.append("✅  "+cmd+" — "+(ver!=null?ver:"found")+"\n"));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(()->log.append("❌  "+cmd+" — NOT FOUND\n"));
            }
        }

        private JLabel settingLabel(String text) {
            JLabel l=new JLabel(text); l.setFont(F_H2); l.setForeground(TEXT_SEC); l.setAlignmentX(LEFT_ALIGNMENT); return l;
        }
        private void styleSettingField(JTextField f) {
            f.setFont(F_MONO); f.setForeground(TEXT_PRI); f.setBackground(BG_INPUT);
            f.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_SUB,1,true),BorderFactory.createEmptyBorder(8,12,8,12)));
        }
        private void styleCheck(JCheckBox cb) {
            cb.setFont(F_BODY); cb.setForeground(TEXT_SEC); cb.setOpaque(false); cb.setFocusPainted(false); cb.setAlignmentX(LEFT_ALIGNMENT);
        }
    }

    // ══════════════════════════════════════════════════════════════════
    //  SHARED UI HELPERS
    // ══════════════════════════════════════════════════════════════════
    static class GlassPanel extends JPanel {
        private final Color bg, border; private final int bw;
        GlassPanel(Color bg,Color border,int bw) { this.bg=bg; this.border=border; this.bw=bw; setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g; aa(g2);
            g2.setColor(bg); g2.fillRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
            g2.setColor(new Color(border.getRed(),border.getGreen(),border.getBlue(),60));
            g2.setStroke(new BasicStroke(bw)); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
        }
    }

    static void aa(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,RenderingHints.VALUE_RENDER_QUALITY);
    }
    static AlphaComposite ac(float a) { return AlphaComposite.getInstance(AlphaComposite.SRC_OVER,Math.max(0f,Math.min(1f,a))); }
    static void radialOrb(Graphics2D g2,float cx,float cy,float r,Color c,float a) {
        g2.setPaint(new RadialGradientPaint(new Point2D.Float(cx,cy),r,new float[]{0f,1f},
                new Color[]{new Color(c.getRed(),c.getGreen(),c.getBlue(),(int)(a*255)),new Color(0,0,0,0)}));
        g2.fillOval((int)(cx-r),(int)(cy-r),(int)(r*2),(int)(r*2));
    }

    // ══════════════════════════════════════════════════════════════════
    //  NEON BUTTON
    // ══════════════════════════════════════════════════════════════════
    static class NeonButton extends JButton {
        private final Color accent; private float hover=0f;
        NeonButton(String text,Color accent,int w,int h) {
            super(text); this.accent=accent;
            setPreferredSize(new Dimension(w,h)); setContentAreaFilled(false); setBorderPainted(false);
            setFocusPainted(false); setForeground(Color.WHITE); setFont(F_BTN);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e){anim(true);}
                public void mouseExited(MouseEvent e){anim(false);}
            });
        }
        private void anim(boolean in) {
            new Timer().scheduleAtFixedRate(new TimerTask() {
                public void run() { hover=in?Math.min(1f,hover+0.14f):Math.max(0f,hover-0.14f); repaint(); if ((in&&hover>=1f)||(!in&&hover<=0f)) cancel(); }
            },0,16);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2=(Graphics2D)g; aa(g2); int w=getWidth(),h=getHeight();
            if (hover>0) {
                for (int i=5;i>=1;i--) {
                    float a=hover*0.06f/i;
                    g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),(int)(a*255)));
                    g2.setStroke(new BasicStroke(i*2f)); g2.drawRoundRect(i,i,w-i*2,h-i*2,10,10);
                }
            }
            float t=isEnabled()?hover:0f;
            int nr=clamp((int)(accent.getRed()/6+(accent.getRed()/3-accent.getRed()/6)*t));
            int ng=clamp((int)(accent.getGreen()/6+(accent.getGreen()/3-accent.getGreen()/6)*t));
            int nb=clamp((int)(accent.getBlue()/6+(accent.getBlue()/3-accent.getBlue()/6)*t));
            g2.setColor(new Color(nr,ng,nb,isEnabled()?200:100)); g2.fillRoundRect(1,1,w-2,h-2,10,10);
            g2.setStroke(new BasicStroke(1.2f));
            g2.setColor(new Color(accent.getRed(),accent.getGreen(),accent.getBlue(),(int)(90+hover*165)));
            g2.drawRoundRect(1,1,w-2,h-2,10,10);
            g2.setFont(getFont()); FontMetrics fm=g2.getFontMetrics();
            g2.setColor(isEnabled()?TEXT_PRI:TEXT_DIM);
            g2.drawString(getText(),(w-fm.stringWidth(getText()))/2,(h-fm.getHeight())/2+fm.getAscent());
        }
        private int clamp(int v){return Math.max(0,Math.min(255,v));}
    }
}