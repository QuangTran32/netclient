package com.example.netcafe.netclient;
import com.sun.jna.platform.win32.*; import javafx.application.*; import javafx.fxml.FXMLLoader; import javafx.geometry.Pos; import javafx.scene.*; import javafx.scene.control.*; import javafx.scene.layout.VBox; import javafx.stage.*;
import java.io.*; import java.net.Socket;

public class LockScreenApp extends Application {
    private WinUser.HHOOK hhk; private PrintWriter out; private BufferedReader in; private ClientMenuController ctl;
    private final String MY_PC = "PC01";

    @Override public void start(Stage st) {
        blockKeys();
        VBox v = new VBox(15); v.setAlignment(Pos.CENTER); v.setStyle("-fx-background-color: black;");
        Label l = new Label("MÁY BỊ KHÓA - " + MY_PC); l.setStyle("-fx-text-fill: red; -fx-font-size: 30;");
        TextField u = new TextField(); u.setMaxWidth(200); u.setPromptText("Tài khoản");
        PasswordField p = new PasswordField(); p.setMaxWidth(200); p.setPromptText("Mật khẩu");
        Button b = new Button("ĐĂNG NHẬP"); Label err = new Label(); err.setStyle("-fx-text-fill: red;");

        b.setOnAction(e -> {
            new Thread(() -> {
                try {
                    Socket s = new Socket("localhost", 8888);
                    out = new PrintWriter(s.getOutputStream(), true); in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                    out.println("LOGIN|" + MY_PC + "|" + u.getText() + "|" + p.getText());
                    String res = in.readLine();
                    Platform.runLater(() -> {
                        if(res.startsWith("SUCCESS")) unlock(st, u.getText(), res.split("\\|")[1]);
                        else err.setText(res.split("\\|")[1]);
                    });
                } catch(Exception ex) { Platform.runLater(() -> err.setText("Lỗi Server")); }
            }).start();
        });
        v.getChildren().addAll(l, u, p, b, err);
        st.setScene(new Scene(v)); st.setFullScreen(true); st.initStyle(StageStyle.UNDECORATED); st.setAlwaysOnTop(true); st.show();
    }

    private void unlock(Stage st, String u, String bal) {
        if(hhk!=null) User32.INSTANCE.UnhookWindowsHookEx(hhk);
        st.close();
        try {
            FXMLLoader l = new FXMLLoader(getClass().getResource("/com/example/netcafe/netclient/ClientMenu.fxml"));
            Parent r = l.load(); ctl = l.getController(); ctl.setup(out, MY_PC, u, bal);
            Stage ms = new Stage(); ms.initStyle(StageStyle.UNDECORATED); ms.setScene(new Scene(r)); ms.setX(1500); ms.setY(50); ms.setAlwaysOnTop(true); ms.show();
            listen();
        } catch(Exception e) {}
    }

    private void listen() {
        new Thread(() -> {
            try {
                String m; while((m=in.readLine())!=null) {
                    if(m.startsWith("CHAT")) { String t = m.split("\\|")[2]; Platform.runLater(() -> ctl.chat(t)); }
                    else if(m.startsWith("MENU_DATA")) { String t = m; Platform.runLater(()     -> ctl.loadM(t)); }
                }
            } catch(Exception e){}
        }).start();
    }

    private void blockKeys() {
        WinUser.LowLevelKeyboardProc k = (n, w, i) -> {
            if(n>=0) switch(i.vkCode) { case 0x5B: case 0x5C: case 0x09: case 0x1B: case 0x73: return new WinDef.LRESULT(1); }
            return User32.INSTANCE.CallNextHookEx(hhk, n, w, new WinDef.LPARAM(com.sun.jna.Pointer.nativeValue(i.getPointer())));
        };
        hhk = User32.INSTANCE.SetWindowsHookEx(User32.WH_KEYBOARD_LL, k, Kernel32.INSTANCE.GetModuleHandle(null), 0);
    }
    public static void main(String[] args) { launch(args); }
}