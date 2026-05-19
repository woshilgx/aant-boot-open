package vip.angryant.project.system.dto;

import lombok.Data;

import java.util.List;

@Data
public class SetUserBusyDto {

    private String busy;
    private List<String> idList;
}
