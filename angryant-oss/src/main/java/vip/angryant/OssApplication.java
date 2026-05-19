package vip.angryant;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * 启动程序
 *
  * @author lgx
n
 * @date 2020-04-30
 */
@SpringBootApplication(scanBasePackages = {"vip.angryant.*"},exclude = { DataSourceAutoConfiguration.class })
public class OssApplication {

    public static void main(String[] args){
        //热部署
        //System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(OssApplication.class, args);
        System.out.println("-----------------------------------------------------\n"
                + "//             ┏┓   ┏┓					//\n"
                + "//            ┏┛┻━━━┛┻┓				        //\n"
                + "//  	      ┃   ☃   ┃		        		//\n"
                + "//            ┃ ┳┛ ┗┳ ┃				        //\n"
                + "//            ┃   ┻   ┃				        //\n"
                + "//            ┗━┓   ┏━┛				        //\n"
                + "//              ┃   ┗━━━┓				//\n"
                + "//              ┃神兽保佑   ┣┓	欢迎使用angry ant ！！！	//\n"
                + "//              ┃启动成功!┏┛				//\n"
                + "//              ┗┓┓┏━┳┓┏┛				//\n"
                + "//               ┃┫┫  ┃┫┫				//\n"
                + "//               ┗┻┛  ┗┻┛				//\n"
                + "------------------------------------------------------------------- \n");
    }
}
