package com.tangent.netstock.assessment.chessrankingapp.vaadin;

import com.tangent.netstock.assessment.chessrankingapp.model.dto.MatchResultDTO;
import com.tangent.netstock.assessment.chessrankingapp.model.entity.Member;
import com.tangent.netstock.assessment.chessrankingapp.utility.Constant;
import com.tangent.netstock.assessment.chessrankingapp.utility.MatchOutcome;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.datepicker.DatePicker;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Route("")
public class LeaderboardView extends VerticalLayout {

    private final Grid<Member> grid = new Grid<>(Member.class, false);
    private final RestTemplate restTemplate = new RestTemplate();
   // private final String BASE_URL = "http://localhost:8080/api/members";
   // private final String MATCH_URL = "http://localhost:8080/api/matches";

    public LeaderboardView() {
        setSizeFull();
        add(new H2(Constant.LEADERBOARD_HEADER));

        configureGrid();
        HorizontalLayout buttons = new HorizontalLayout(
                new Button(Constant.ADD_MEMBER, e -> openMemberForm(null)),
                new Button(Constant.RECORD_MATCH, e -> openMatchDialog())
        );

        add(buttons, grid);
        refreshGrid();
    }

    private void configureGrid() {
        grid.addColumn(Member::getRank).setHeader(Constant.RANK).setAutoWidth(true);
        grid.addColumn(m -> m.getFirstName() + " " + m.getLastName()).setHeader(Constant.NAME).setAutoWidth(true);
        grid.addColumn(Member::getEmail).setHeader(Constant.EMAIL).setAutoWidth(true);
        grid.addColumn(Member::getGamesPlayed).setHeader(Constant.GAMES_PLAYED).setAutoWidth(true);
        grid.addColumn(Member::getBirthday).setHeader(Constant.BIRTHDAY).setAutoWidth(true);

        grid.addComponentColumn(member -> {
            Button edit = new Button(Constant.EDIT, e -> openMemberForm(member));
            Button delete = new Button(Constant.DELETE, e -> {
                restTemplate.delete(Constant.BASE_URL + "/" + member.getId());
                refreshGrid();
                Notification.show(Constant.DELETE_NOTIFICATION);
            });
            return new HorizontalLayout(edit, delete);
        }).setHeader(Constant.ACTIONS);
    }

    private void refreshGrid() {
        Member[] members = restTemplate.getForObject(Constant.BASE_URL + "/leaderboard", Member[].class);
        if (members != null) {
            grid.setItems(Arrays.asList(members));
        }
    }

    private void openMemberForm(Member member) {
        Dialog dialog = new Dialog();
        dialog.setWidth("400px");

        TextField firstName = new TextField(Constant.FIRSTNAME);
        TextField lastName = new TextField(Constant.LASTNAME);
        EmailField email = new EmailField(Constant.EMAIL);
        DatePicker birthday = new DatePicker(Constant.BIRTHDAY);
        IntegerField gamesPlayed = new IntegerField(Constant.GAMES_PLAYED);

        FormLayout formLayout = new FormLayout(firstName, lastName, email, birthday, gamesPlayed);
        dialog.add(formLayout);

        if (member != null) {
            firstName.setValue(member.getFirstName());
            lastName.setValue(member.getLastName());
            email.setValue(member.getEmail());
            birthday.setValue(member.getBirthday());
            gamesPlayed.setValue(member.getGamesPlayed());
        }

        Button saveButton = new Button(Constant.SAVE, event -> {
            Member m = member == null ? new Member() : member;
            m.setFirstName(firstName.getValue());
            m.setLastName(lastName.getValue());
            m.setEmail(email.getValue());
            m.setBirthday(birthday.getValue());
            m.setGamesPlayed(gamesPlayed.getValue());

            if (member == null) {
                restTemplate.postForObject(Constant.BASE_URL, m, Member.class);
                Notification.show(Constant.ADDED_NOTIFICATION);
            } else {
                restTemplate.put(Constant.BASE_URL + "/" + m.getId(), m);
                Notification.show(Constant.UPDATE_NOTIFICATION);
            }

            dialog.close();
            refreshGrid();
        });

        dialog.getFooter().add(saveButton, new Button("Cancel", e -> dialog.close()));
        dialog.open();
    }

    private void openMatchDialog() {
        Dialog dialog = new Dialog();
        dialog.setWidth("400px");
        dialog.setHeaderTitle("Record Match Result");

        ComboBox<Member> player1 = new ComboBox<>("Player 1");
        ComboBox<Member> player2 = new ComboBox<>("Player 2");
        ComboBox<MatchOutcome> outcome = new ComboBox<>("Match Outcome");

        List<Member> allMembers = Arrays.asList(Objects.requireNonNull(restTemplate.getForObject(Constant.BASE_URL + "/leaderboard", Member[].class)));
        player1.setItems(allMembers);
        player2.setItems(allMembers);
        player1.setItemLabelGenerator(m -> m.getFirstName() + " " + m.getLastName());
        player2.setItemLabelGenerator(m -> m.getFirstName() + " " + m.getLastName());

        outcome.setItems(MatchOutcome.values());

        FormLayout formLayout = new FormLayout(player1, player2, outcome);
        dialog.add(formLayout);

        Button submit = new Button("Submit", event -> {
            if (player1.getValue() == null || player2.getValue() == null || outcome.getValue() == null) {
                Notification.show("Please complete all fields", 3000, Notification.Position.MIDDLE);
                return;
            }
            if (player1.getValue().getId().equals(player2.getValue().getId())) {
                Notification.show("Players must be different", 3000, Notification.Position.MIDDLE);
                return;
            }

            MatchResultDTO dto = new MatchResultDTO();
            dto.setPlayer1Id(player1.getValue().getId());
            dto.setPlayer2Id(player2.getValue().getId());
            dto.setOutcome(outcome.getValue());

            restTemplate.postForEntity(Constant.MATCH_URL, dto, Void.class);
            Notification.show("Match recorded and rankings updated");

            dialog.close();
            refreshGrid();
        });

        dialog.getFooter().add(submit, new Button("Cancel", e -> dialog.close()));
        dialog.open();
    }
}

