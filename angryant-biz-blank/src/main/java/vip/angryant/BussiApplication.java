package vip.angryant;


import org.apache.catalina.connector.Connector;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.web.embedded.tomcat.TomcatConnectorCustomizer;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.context.annotation.Bean;


/**
 * 启动程序
 *
 * @author lgx
 * @date 2020-04-30
 */
@SpringBootApplication(scanBasePackages = {"vip.angryant.*"}, exclude = {DataSourceAutoConfiguration.class})
public class BussiApplication {

    public static void main(String[] args) {
        //热部署
        //System.setProperty("spring.devtools.restart.enabled", "false");
        SpringApplication.run(BussiApplication.class, args);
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

    @Bean
    public TomcatServletWebServerFactory webServerFactory() {
        TomcatServletWebServerFactory factory = new TomcatServletWebServerFactory();
        factory.addConnectorCustomizers(new TomcatConnectorCustomizer() {
            @Override
            public void customize(Connector connector) {
                connector.setProperty("relaxedPathChars", "\"<>[\\]^`{|}");
                connector.setProperty("relaxedQueryChars", "\"<>[\\]^`{|}");
            }
        });
        return factory;
    }
}
