package com.example.netcafe.netclient;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.io.PrintWriter;

public class ClientMenuController {
    @FXML private Label lblPc, lblUser, lblBal, lblTime;
    @FXML private VBox foodBox;
    @FXML private TextArea chatArea;
    @FXML private TextField chatIn;

    private PrintWriter out;
    private String pc, usr;

    public void setup(PrintWriter o, String p, String u, String b) {
        this.out = o;
        this.pc = p;
        this.usr = u;

        lblPc.setText(p);
        lblUser.setText(u);
        lblBal.setText(b + " đ");

        // TỰ ĐỘNG TÍNH THỜI GIAN CÒN LẠI (Dựa trên giá 12.000đ/giờ)
        try {
            int balance = Integer.parseInt(b);
            int totalMinutes = (balance * 60) / 12000;
            int hours = totalMinutes / 60;
            int mins = totalMinutes % 60;
            lblTime.setText(hours + "h " + mins + "m");
        } catch (Exception e) {
            lblTime.setText("N/A");
        }

        // Xin danh sách đồ ăn từ Server
        out.println("GET_MENU");
    }

    public void loadM(String d) {
        foodBox.getChildren().clear();
        String[] i = d.split("\\|");

        for(int j = 1; j < i.length; j++) {
            String[] x = i[j].split("-");
            if(x.length < 2) continue; // Bỏ qua nếu dữ liệu lỗi

            HBox r = new HBox(15);
            r.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            r.getStyleClass().add("food-card");

            VBox info = new VBox(5);
            Label n = new Label(x[0]);
            n.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");

            Label priceLbl = new Label(x[1] + " đ");
            priceLbl.setStyle("-fx-text-fill: #38bdf8; -fx-font-weight: bold;");
            info.getChildren().addAll(n, priceLbl);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button btn = new Button("Gọi món");
            btn.getStyleClass().add("btn-order");
            btn.setOnAction(e -> {
                out.println("ORDER_FOOD|" + pc + "|" + x[0]);
                chat("Đã đặt: " + x[0]);
            });

            r.getChildren().addAll(info, spacer, btn);
            foodBox.getChildren().add(r);
        }
    }

    @FXML
    private void sendChat() {
        String msg = chatIn.getText();
        if(msg.isEmpty()) return;
        out.println("CHAT|" + pc + "|" + msg);
        chat("BẠN: " + msg);
        chatIn.clear();
    }

    @FXML
    private void logout() {
        out.println("LOGOUT|" + pc + "|" + usr);
        System.exit(0);
    }

    public void chat(String m) {
        chatArea.appendText(m + "\n");
    }
}