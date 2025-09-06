package com.pikapika.control;

//import com.apple.eawt.Application;
import com.pikapika.utils.Utils;
import com.pikapika.view.MenuView;
import com.pikapika.view.Pikachu;
import com.pikapika.view.PlayGameView;
import com.pikapika.view.SplashView;
import com.pikapika.utils.AudioPlayer; // Thêm dòng này
import com.pikapika.view.SettingDialog;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Random;

import static com.pikapika.utils.Utils.MAP_COL;
import static com.pikapika.utils.Utils.MAP_ROW;
import com.pikapika.view.PauseMenuView;
import com.pikapika.view.PauseMenuView.PauseMenuListener;

/**
 * Created by anonymousjp on 5/20/17.
 */
public class GameController extends JFrame {

    private AudioPlayer bgMusicPlayer;
    private AudioPlayer effectPlayer;
    private int highScore = 0;
    private int currentVolume = 100;

    /**
     *
     */
    private SplashView splashView;

    /**
     *
     */
    private MenuView menuView;

    /**
     *
     */
    private PlayGameView playGameView;

    private PauseMenuView pauseMenuView;

    /**
     *
     */
    private Matrix matrix;

    /**
     *
     */
    private Timer timer;

    /**
     *
     */
    private int countDown;

    /**
     *
     */
    private int score;  // luu score cong them 100 moi lan chon dung

    /**
     * luu score cua man choi truoc do, scoreHienTai = scoreSum + score;
     */
    private int scoreSum;

    /**
     *
     */
    private int mapNumber;

    /**
     *
     */
    private int coupleDone;

    /**
     *
     */
    private ActionListener timeAction;

    private void loadHighScore() {
        try {
            java.io.File file = new java.io.File("highscore.dat");      // Điểm số được tải từ file highscore.dat khi game bắt đầu, thông qua hàm loadHighScore().
            if (file.exists()) {
                java.util.Scanner sc = new java.util.Scanner(file);
                if (sc.hasNextInt()) {
                    highScore = sc.nextInt();
                }
                sc.close();
            }
        } catch (Exception e) {
            highScore = 0;
        }
    }

    private void saveHighScore() {                                                                 //Lưu điểm cao: Khi điểm hiện tại của người chơi (score) vượt qua highScore,
                                                                                                  //điểm mới sẽ được lưu lại vào file highscore.dat thông qua hàm saveHighScore() và updateHighScore().
        try {
            java.io.PrintWriter pw = new java.io.PrintWriter("highscore.dat");
            pw.println(highScore);
            pw.close();
        } catch (Exception e) {
            // ignore
        }
    }

    private void updateHighScore() {
        if (score > highScore) {
            highScore = score;
            saveHighScore();
        }
    }

    /**
     *
     * @param title Hiển thị tên cửa sổ game mới
     * @throws HeadlessException Không báo lỗi
     */
    public GameController(String title) throws HeadlessException {
        super(title);
         loadHighScore();                                                                   //Tải điểm cao khi game bắt đầu
        Image icon = (new ImageIcon(getClass().getResource("/com/pikapika/resources/pika_icon.png"))).getImage();
        setIconImage(icon);
//        Application.getApplication().setDockIconImage(icon);
        setResizable(true); // Cho phép phóng to cửa sổ
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    @Override
    protected void frameInit() {
        super.frameInit();
        this.bgMusicPlayer = new AudioPlayer();                                                     //đối tượng AudioPlayer được tạo ra để quản lý nhạc nền và hiệu ứng âm thanh.
        this.effectPlayer = new AudioPlayer();
        bgMusicPlayer.playSound("/com/pikapika/resources/bg_music.wav", true);                      // Nhạc nền được phát ngay sau khi khởi tạo và được lặp lại liên tục.
        bgMusicPlayer.setVolume(currentVolume); // Đặt âm lượng mặc định ngay sau khi playSound
        //Khởi tạo splash view
        this.splashView = new SplashView("/com/pikapika/resources/splash_background.png");
        this.splashView.setSize(Utils.WINDOW_WIDTH, Utils.WINDOW_HEIGHT);

        //Khởi tạo menu view
        this.menuView = new MenuView("/com/pikapika/resources/menu_bg.png");
        this.menuView.setSize(Utils.WINDOW_WIDTH, Utils.WINDOW_HEIGHT);

        //Khởi tạo màn chơi
        this.playGameView = new PlayGameView(MAP_ROW, MAP_COL);
        this.playGameView.setSize(Utils.WINDOW_WIDTH, Utils.WINDOW_HEIGHT);

        this.pauseMenuView = new PauseMenuView("/com/pikapika/resources/menu_bg.png");
        this.pauseMenuView.setSize(Utils.WINDOW_WIDTH, Utils.WINDOW_HEIGHT);

        //Khởi tạo ma trận thuật toán
        this.matrix = new Matrix(MAP_ROW, MAP_COL);

        this.timeAction = new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                --countDown;
                playGameView.updateProgress(countDown);
                playGameView.updateTimer("Time: " + countDown);
                if (countDown == 0) {
                    timer.stop();
                    updateHighScore();                                               //Cập nhật và lưu điểm cao khi kết thúc màn chơi   Khi hết giờ:
                    JOptionPane.showMessageDialog(null, "TIME OUT, GAME OVER!");
                    playGameView.setVisible(false);
                    menuView.setVisible(true);
                }
            }
        };
        this.bgMusicPlayer = new AudioPlayer();
        this.effectPlayer = new AudioPlayer();
        bgMusicPlayer.playSound("/com/pikapika/resources/bg_music.wav", true); // Phát nhạc nền lặp lại

        this.timer = new Timer(1000, timeAction);

        this.splashView.setLoadingListener(new SplashView.OnLoadingListener() {
            @Override
            public void onStartLoading() {}
            @Override
            public void onLoading() {}
            @Override
            public void onStopLoading() {
                splashView.setVisible(false);
                menuView.setVisible(true);
            }
        });

        //
        menuView.setOnClickMenuListener(new MenuView.OnClickMenuListener() {
            @Override
            public void onGuideClicked() {
                JOptionPane.showMessageDialog(null,
                        "HƯỚNG DẪN CHƠI:\n"
                        + "- Chọn hai hình Pikachu giống nhau để nối.\n"
                        + "- Nếu nối được, hai hình sẽ biến mất và bạn được cộng điểm.\n"
                        + "- Nếu nối sai, hãy thử lại.\n"
                        + "- Hoàn thành tất cả cặp hình để thắng cuộc!"
                );
            }

            @Override
            public void onAboutClicked() {
                JOptionPane.showMessageDialog(null,
                        "THÀNH VIÊN NHÓM:\n"
                        + "- 1. Nguyễn Hải Huy\n"
                        + "- 2. Trần Thị Thúy Quyên\n"
                        + "- 3. Lê Võ Phước Sang\n"
                        + "- 4. Nguyễn Hải Hà\n"
                        + "- 5. Nguyễn Phúc Bảo\n"
                        + "- 6. Huỳnh Kiến Minh\n"
                );
            }

            @Override
            public void onNewGameClicked(int type) {
                menuView.setVisible(false);

                //Khởi tạo màn chơi mới
                playGameView.renderMap(matrix.renderMatrix());

                int i = (new Random()).nextInt(5);
                playGameView.setBackgroundImage("../resources/bg_" + i + ".png");

                score = 0;
                scoreSum = 0;
                mapNumber = 1;
                coupleDone = 0;

                switch (type) {
                    case MenuView.TYPE_EASY:
                        countDown = 120;
                        break;
                    case MenuView.TYPE_MEDIUM:
                        countDown = 100;
                        break;
                    case MenuView.TYPE_HARD:
                        countDown = 80;
                        break;
                    default:
                        break;
                }
                playGameView.updateMaxProgress(countDown);
                playGameView.updateScore("Score: " + score);
                playGameView.updateTimer("Time: " + countDown);
                playGameView.updateMapNum("Map: " + mapNumber);
                playGameView.setVisible(true);
                timer.start();
            }

            @Override
            public void onSettingClicked() {
                SettingDialog dialog = new SettingDialog(GameController.this, score, highScore, currentVolume, bgMusicPlayer);    //Điểm cao nhất    highScore
                dialog.setVisible(true);

                int newVolume = dialog.getVolume();
                currentVolume = newVolume;
                bgMusicPlayer.setVolume(currentVolume); // Đảm bảo set lại khi đóng dialog
            }

            @Override
            public void onQuitClicked() {
                dispose();
            }
        });

        this.playGameView.setPlayGameListener(new PlayGameView.PlayGameListener() {
            @Override
            public void onReplayClicked() {
                playGameView.updateMap(matrix.renderMatrix());
                score = scoreSum;
                coupleDone = 0;
                countDown = playGameView.getMaxCountDown();
                playGameView.updateMaxProgress(countDown);
                playGameView.updateScore("Score: " + score);
                playGameView.updateTimer("Time: " + countDown);
                playGameView.updateMapNum("Map: " + mapNumber);
            }

            @Override
            public void onPauseClicked() {
                timer.stop();
                playGameView.setVisible(false);
                pauseMenuView.setVisible(true);
            }

            @Override
            public void onPikachuClicked(int clickCounter, Pikachu... pikachus) {
                if (clickCounter == 1) {
                    pikachus[0].drawBorder(Color.red);
                } else if (clickCounter == 2) {
                    pikachus[1].drawBorder(Color.red);
                    if (matrix.algorithm(pikachus[0], pikachus[1])) {
                        effectPlayer.playSound("/com/pikapika/resources/eat_pair.wav", false);                     //Âm thanh khi chọn đúng: Khi người chơi nối đúng một cặp

                        //Ẩn pikachu nếu chọn đúng
                        matrix.setXY(pikachus[0], 0);
                        matrix.setXY(pikachus[1], 0);

                        pikachus[0].removeBorder();
                        pikachus[1].removeBorder();

                        pikachus[0].setVisible(false);
                        pikachus[1].setVisible(false);

                        //Tăng số cặp chọn đúng lên 1
                        coupleDone++;

                        score += 100;

                        playGameView.updateScore("Score: " + score);

                        if (!matrix.canPlay() && coupleDone < (matrix.getRow() - 2) * (matrix.getCol() - 2) / 2) {
                            timer.stop();
                            updateHighScore();                                                         //Cập nhật và lưu điểm cao khi kết thúc màn chơi Khi không còn nước đi:
                            JOptionPane.showMessageDialog(null, "Không thể chơi tiếp!");
                            playGameView.setVisible(false);
                            menuView.setVisible(true);
                        }

                        if (coupleDone == (matrix.getRow() - 2) * (matrix.getCol() - 2) / 2) {
                            ++mapNumber;
                            if (mapNumber <= 3) {
                                score = countDown * 10 + 500;
                                scoreSum += score;
                                score = scoreSum;
                                countDown = playGameView.getMaxCountDown() - 10 * mapNumber;
                                coupleDone = 0;

                                playGameView.updateMaxProgress(countDown);
                                playGameView.updateMap(matrix.renderMatrix());
                                playGameView.updateTimer("Time: " + countDown);
                                playGameView.updateMapNum("Map: " + mapNumber);
                                playGameView.updateScore("Score: " + score);
                            } else {
                                // TODO : chuc mung chien thang!
                                timer.stop();
                                 updateHighScore();                                     // Cập nhật và lưu điểm cao khi kết thúc màn chơi Khi chiến thắng:
                                JOptionPane.showMessageDialog(null, " CHUC MUNG WINNER !");
                                playGameView.setVisible(false);
                                menuView.setVisible(true);
                            }
                        }
                    } else {
                        effectPlayer.playSound("/com/pikapika/resources/wrong_choice.wav", false); // Thêm dòng này    Âm thanh khi chọn sai: Khi người chơi nối đúng một cặp
                        pikachus[0].removeBorder();
                        pikachus[1].removeBorder();      
                        playGameView.setCountClicked(0);
                    }
                }
            }
        });

        this.pauseMenuView.setPauseMenuListener(new PauseMenuListener() {
            @Override
            public void onContinueCliked() {
                pauseMenuView.setVisible(false);
                playGameView.setVisible(true);
                timer.start();
            }

            @Override
            public void onBackMenuClicked() {
                pauseMenuView.setVisible(false);
                menuView.setVisible(true);
            }

            @Override
            public void onQuitClicked() {
                bgMusicPlayer.stop();
                dispose();
            }

        });

        // Thêm các panel vào JFrame đúng thứ tự
        this.setLayout(new CardLayout());
        this.add(splashView, "splash");
        this.add(menuView, "menu");
        this.add(playGameView, "play");
        this.add(pauseMenuView, "pause");
    }

    /**
     *
     */
    public void start() {
        splashView.start();
        setVisible(true);
    }
}
