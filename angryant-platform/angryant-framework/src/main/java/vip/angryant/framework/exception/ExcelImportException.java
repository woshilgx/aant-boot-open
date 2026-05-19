package vip.angryant.framework.exception;

import lombok.Getter;

/**
 * @author xhq
 * @version 1.0.0
 * @Description TODO
 * @createTime 2022年03月09日 13:57:00
 */
@Getter
public class ExcelImportException extends RuntimeException {

    private boolean allFail;

    ExcelImportException(String message,boolean allFail){
        super(message);
        this.allFail = allFail;
    }
}
