package com.example.theatre;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class TheatreApplication extends Application {
    private final TheatreService service = new TheatreService();
    private UserAccount currentUser;
    private Stage stage;
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @Override public void start(Stage primaryStage) {
        stage=primaryStage;
        stage.setTitle("Театр — система управления");
        if (!showLogin()) { stage.close(); return; }
        showMainWindow();
    }

    private boolean showLogin() {
        Dialog<ButtonType> dialog=new Dialog<>();
        dialog.setTitle("Вход в систему");
        dialog.setHeaderText("Добро пожаловать в систему «Театр»");
        ButtonType login=new ButtonType("Войти",ButtonBar.ButtonData.OK_DONE);
        ButtonType register=new ButtonType("Регистрация",ButtonBar.ButtonData.OTHER);
        dialog.getDialogPane().getButtonTypes().addAll(login,register,ButtonType.CANCEL);
        TextField username=new TextField(); username.setPromptText("Логин");
        PasswordField password=new PasswordField(); password.setPromptText("Пароль");
        Label hint=new Label("Тестовые учётные записи: admin/admin123, cashier/cashier123, viewer/viewer123");
        VBox content=new VBox(10,new Label("Имя пользователя"),username,new Label("Пароль"),password,hint);
        content.setPadding(new Insets(12)); dialog.getDialogPane().setContent(content);
        while(true) {
            Optional<ButtonType> result=dialog.showAndWait();
            if(result.isEmpty()||result.get()==ButtonType.CANCEL)return false;
            if(result.get()==register){
                TextInputDialog u=new TextInputDialog();u.setTitle("Регистрация");u.setHeaderText("Создание аккаунта зрителя");u.setContentText("Логин:");
                Optional<String> name=u.showAndWait(); if(name.isEmpty())continue;
                TextInputDialog p=new TextInputDialog();p.setTitle("Регистрация");p.setHeaderText("Пароль не короче 6 символов");p.setContentText("Пароль:");
                Optional<String> pass=p.showAndWait(); if(pass.isEmpty())continue;
                if(service.register(name.get(),pass.get())) info("Регистрация","Аккаунт создан. Теперь войдите в систему.");
                else error("Регистрация","Логин занят или пароль короче 6 символов.");
                continue;
            }
            UserAccount found=service.login(username.getText().trim(),password.getText());
            if(found!=null){currentUser=found;return true;}
            error("Вход не выполнен","Неверный логин или пароль. Возможно, учётная запись заблокирована.");
        }
    }

    private void showMainWindow() {
        TabPane tabs=new TabPane();
        tabs.getTabs().add(tab("Мероприятия",eventsPane()));
        tabs.getTabs().add(tab("Актёры",actorsPane()));
        tabs.getTabs().add(tab("Билеты",ticketsPane()));
        tabs.getTabs().add(tab("Отзывы",reviewsPane()));
        tabs.getTabs().add(tab("Аналитика",analyticsPane()));
        if(admin())tabs.getTabs().add(tab("Пользователи",usersPane()));
        Label userLabel=new Label("Пользователь: "+currentUser.getUsername()+" · "+currentUser.getRole().title());
        Button logout=new Button("Выйти");
        logout.setOnAction(e->{if(showLogin())showMainWindow();else stage.close();});
        HBox top=new HBox(12,userLabel,new Region(),logout);HBox.setHgrow(top.getChildren().get(1),Priority.ALWAYS);
        top.setPadding(new Insets(12));
        BorderPane root=new BorderPane(tabs);root.setTop(top);
        Scene scene=new Scene(root,1050,680);
        stage.setScene(scene);stage.show();
    }

    private Tab tab(String name,javafx.scene.Node node){Tab t=new Tab(name,node);t.setClosable(false);return t;}
    private VBox page(javafx.scene.Node... nodes){VBox v=new VBox(10,nodes);v.setPadding(new Insets(14));return v;}
    private boolean admin(){return currentUser.getRole()==Role.ADMIN;}
    private boolean staff(){return currentUser.getRole()==Role.ADMIN||currentUser.getRole()==Role.CASHIER;}
    private void info(String title,String message){Alert a=new Alert(Alert.AlertType.INFORMATION,message,ButtonType.OK);a.setTitle(title);a.setHeaderText(null);a.showAndWait();}
    private void error(String title,String message){Alert a=new Alert(Alert.AlertType.ERROR,message,ButtonType.OK);a.setTitle(title);a.setHeaderText(null);a.showAndWait();}
    private boolean confirm(String message){Alert a=new Alert(Alert.AlertType.CONFIRMATION,message,ButtonType.OK,ButtonType.CANCEL);return a.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK;}

    private TableView<TheatreEvent> eventTable() {
        TableView<TheatreEvent> table=new TableView<>();
        table.getColumns().add(column("Название","title",220));
        table.getColumns().add(column("Тип","type",100));
        TableColumn<TheatreEvent,String> date=new TableColumn<>("Дата и время");
        date.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().getDateTime().format(dateFormat)));date.setPrefWidth(150);
        table.getColumns().add(date);table.getColumns().add(column("Зал","hall",130));
        table.getColumns().add(column("Режиссёр","director",130));
        TableColumn<TheatreEvent,String> price=new TableColumn<>("Цена от");
        price.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(String.format("%.2f ₽",c.getValue().getBasePrice())));price.setPrefWidth(100);
        table.getColumns().add(price);
        return table;
    }
    private TableColumn<TheatreEvent,String> column(String title,String field,int width){
        TableColumn<TheatreEvent,String> c=new TableColumn<>(title);c.setCellValueFactory(new PropertyValueFactory<>(field));c.setPrefWidth(width);return c;
    }

    private VBox eventsPane() {
        TableView<TheatreEvent> table=eventTable();TextField search=new TextField();search.setPromptText("Поиск по названию, типу или залу");
        Runnable refresh=()->{String q=search.getText().toLowerCase();table.setItems(FXCollections.observableArrayList(service.events().stream()
                .filter(e->(e.getTitle()+" "+e.getType()+" "+e.getHall()).toLowerCase().contains(q)).toList()));};
        search.textProperty().addListener((o,a,b)->refresh.run());refresh.run();
        Button details=new Button("Подробнее");details.setOnAction(e->{TheatreEvent x=table.getSelectionModel().getSelectedItem();if(x!=null)showEventDetails(x);});
        Button buy=new Button("Купить билет");buy.setOnAction(e->{TheatreEvent x=table.getSelectionModel().getSelectedItem();if(x!=null)purchase(x);});
        Button add=new Button("Добавить");add.setOnAction(e->{if(!admin())return;TheatreEvent x=eventDialog(null);if(x!=null){service.addEvent(x);refresh.run();}});
        Button edit=new Button("Изменить");edit.setOnAction(e->{if(!admin())return;TheatreEvent x=table.getSelectionModel().getSelectedItem();if(x!=null&&eventDialog(x)!=null)refresh.run();});
        Button assign=new Button("Распределить роли");assign.setOnAction(e->{if(!admin())return;TheatreEvent x=table.getSelectionModel().getSelectedItem();if(x!=null)assignRole(x);});
        Button delete=new Button("Удалить");delete.setOnAction(e->{if(!admin())return;TheatreEvent x=table.getSelectionModel().getSelectedItem();if(x!=null&&confirm("Удалить мероприятие «"+x.getTitle()+"»?")){if(!service.deleteEvent(x))error("Удаление запрещено","На мероприятие уже проданы билеты. Его нельзя удалить.");refresh.run();}});
        HBox actions=new HBox(8,details,buy);if(admin())actions.getChildren().addAll(add,edit,assign,delete);
        return page(new Label("Репертуар и расписание"),search,table,actions);
    }

    private TheatreEvent eventDialog(TheatreEvent old) {
        Dialog<ButtonType>d=new Dialog<>();d.setTitle(old==null?"Новое мероприятие":"Редактирование мероприятия");
        ButtonType ok=new ButtonType("Сохранить",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(ok,ButtonType.CANCEL);
        TextField title=new TextField(old==null?"":old.getTitle());
        ComboBox<String> type=new ComboBox<>(FXCollections.observableArrayList("Спектакль","Концерт"));type.setValue(old==null?"Спектакль":old.getType());
        TextField date=new TextField(old==null?LocalDateTime.now().plusDays(1).withHour(19).withMinute(0).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")):old.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        TextField hall=new TextField(old==null?"Большой зал":old.getHall());
        TextField director=new TextField(old==null?"":old.getDirector());
        TextField premiere=new TextField(old==null?"":old.getPremiereDate());
        TextField description=new TextField(old==null?"":old.getDescription());
        TextField capacity=new TextField(old==null?"100":String.valueOf(old.getCapacity()));
        TextField price=new TextField(old==null?"1000":String.valueOf(old.getBasePrice()));
        GridPane g=new GridPane();g.setHgap(10);g.setVgap(8);g.setPadding(new Insets(12));
        String[] labels={"Название","Тип","Дата (гггг-ММ-дд ЧЧ:мм)","Зал","Режиссёр","Дата премьеры","Описание","Количество мест","Базовая цена"};
        javafx.scene.Node[] fields={title,type,date,hall,director,premiere,description,capacity,price};
        for(int i=0;i<labels.length;i++){g.add(new Label(labels[i]),0,i);g.add(fields[i],1,i);}
        d.getDialogPane().setContent(g);
        Optional<ButtonType> result=d.showAndWait();if(result.isEmpty()||result.get()!=ok)return null;
        try{
            if(title.getText().isBlank()||hall.getText().isBlank())throw new IllegalArgumentException("Название и зал обязательны.");
            LocalDateTime dt=LocalDateTime.parse(date.getText(),DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
            int cap=Integer.parseInt(capacity.getText());double p=Double.parseDouble(price.getText());
            if(cap<1||p<0)throw new IllegalArgumentException("Количество мест должно быть положительным, цена — неотрицательной.");
            if(old==null)return new TheatreEvent(service.newId(),title.getText().trim(),type.getValue(),dt,hall.getText().trim(),director.getText(),premiere.getText(),description.getText(),cap,p);
            service.updateEvent(old,title.getText().trim(),type.getValue(),dt,hall.getText().trim(),director.getText(),premiere.getText(),description.getText(),cap,p);
            return old;
        }catch(Exception ex){error("Проверка данных",ex.getMessage()==null?"Проверьте введённые данные.":ex.getMessage());return null;}
    }

    private void showEventDetails(TheatreEvent e){
        StringBuilder s=new StringBuilder("Тип: "+e.getType()+"\nДата: "+e.getDateTime().format(dateFormat)+"\nЗал: "+e.getHall()+"\n");
        if(e.getType().equals("Спектакль"))s.append("Режиссёр: ").append(e.getDirector()).append("\nПремьера: ").append(e.getPremiereDate()).append("\n");
        s.append("Описание: ").append(e.getDescription()).append("\n");
        List<RoleAssignment> cast=service.assignments().stream().filter(a->a.getEventId()==e.getId()).toList();
        if(!cast.isEmpty()){s.append("\nРаспределение ролей:\n");for(RoleAssignment a:cast){Actor actor=service.findActor(a.getActorId());s.append(a.getRoleName()).append(" — ").append(actor==null?"Актёр удалён":actor.getFullName()).append("\n");}}
        s.append("\nОтзывы:\n");
        List<Review> rs=service.reviews().stream().filter(r->r.getEventId()==e.getId()).toList();
        if(rs.isEmpty())s.append("Отзывов пока нет.");else for(Review r:rs)s.append("★".repeat(r.getRating())).append(" — ").append(r.getUsername()).append(": ").append(r.getText()).append("\n");
        double avg=service.averageRating(e.getId());if(avg>0)s.append("\nСредняя оценка: ").append(String.format("%.2f",avg));
        info(e.getTitle(),s.toString());
    }

    private void assignRole(TheatreEvent event){
        if(!event.getType().equals("Спектакль")){info("Распределение ролей","Роли назначаются только для спектаклей.");return;}
        if(service.actors().isEmpty()){info("Нет актёров","Сначала добавьте актёров в справочник.");return;}
        Dialog<ButtonType>d=new Dialog<>();d.setTitle("Распределение ролей");ButtonType ok=new ButtonType("Назначить",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(ok,ButtonType.CANCEL);
        TextField role=new TextField();role.setPromptText("Например, Хлестаков");
        ComboBox<Actor> actor=new ComboBox<>(FXCollections.observableArrayList(service.actors()));actor.setPromptText("Выберите актёра");
        actor.setCellFactory(v->new ListCell<>(){@Override protected void updateItem(Actor a,boolean empty){super.updateItem(a,empty);setText(empty||a==null?null:a.getFullName());}});
        actor.setButtonCell(new ListCell<>(){@Override protected void updateItem(Actor a,boolean empty){super.updateItem(a,empty);setText(empty||a==null?null:a.getFullName());}});
        GridPane g=new GridPane();g.setPadding(new Insets(12));g.setHgap(8);g.setVgap(8);g.addRow(0,new Label("Спектакль"),new Label(event.getTitle()));g.addRow(1,new Label("Роль"),role);g.addRow(2,new Label("Актёр"),actor);d.getDialogPane().setContent(g);
        if(d.showAndWait().orElse(ButtonType.CANCEL)==ok){if(actor.getValue()==null||!service.assignRole(event,actor.getValue(),role.getText()))error("Не удалось назначить","Укажите роль и актёра. Проверьте, что эта роль и актёр ещё не назначены в данном спектакле.");else info("Готово","Актёр назначен на роль.");}
    }

    private VBox actorsPane(){
        TableView<Actor> t=new TableView<>();
        t.getColumns().add(actorCol("ФИО","fullName",220));t.getColumns().add(actorCol("Стаж","experience",130));t.getColumns().add(actorCol("Основные роли","mainRoles",400));
        t.setItems(FXCollections.observableArrayList(service.actors()));
        Button add=new Button("Добавить актёра"),edit=new Button("Изменить"),del=new Button("Удалить");
        add.setOnAction(e->{if(!admin())return;Actor a=actorDialog(null);if(a!=null){service.addActor(a);t.setItems(FXCollections.observableArrayList(service.actors()));}});
        edit.setOnAction(e->{if(!admin())return;Actor a=t.getSelectionModel().getSelectedItem();if(a!=null){actorDialog(a);t.refresh();}});
        del.setOnAction(e->{if(!admin())return;Actor a=t.getSelectionModel().getSelectedItem();if(a!=null&&confirm("Удалить актёра?")){if(!service.deleteActor(a))error("Удаление запрещено","Актёр назначен на роль. Сначала измените распределение ролей.");t.setItems(FXCollections.observableArrayList(service.actors()));}});
        HBox buttons=new HBox(8);if(admin())buttons.getChildren().addAll(add,edit,del);
        return page(new Label("Актёрский состав"),t,buttons);
    }
    private TableColumn<Actor,String> actorCol(String title,String field,int width){TableColumn<Actor,String>c=new TableColumn<>(title);c.setCellValueFactory(new PropertyValueFactory<>(field));c.setPrefWidth(width);return c;}
    private Actor actorDialog(Actor old){
        Dialog<ButtonType>d=new Dialog<>();d.setTitle(old==null?"Новый актёр":"Изменение данных актёра");ButtonType ok=new ButtonType("Сохранить",ButtonBar.ButtonData.OK_DONE);d.getDialogPane().getButtonTypes().addAll(ok,ButtonType.CANCEL);
        TextField name=new TextField(old==null?"":old.getFullName()),exp=new TextField(old==null?"":old.getExperience()),roles=new TextField(old==null?"":old.getMainRoles());
        GridPane g=new GridPane();g.setPadding(new Insets(12));g.setHgap(8);g.setVgap(8);g.addRow(0,new Label("ФИО"),name);g.addRow(1,new Label("Стаж"),exp);g.addRow(2,new Label("Основные роли"),roles);d.getDialogPane().setContent(g);
        if(d.showAndWait().orElse(ButtonType.CANCEL)!=ok)return null;
        if(name.getText().isBlank()){error("Ошибка","ФИО обязательно.");return null;}
        if(old==null)return new Actor(service.newId(),name.getText(),exp.getText(),roles.getText());
        service.updateActor(old,name.getText(),exp.getText(),roles.getText());return old;
    }

    private VBox ticketsPane(){
        TableView<Ticket> t=new TableView<>();
        t.getColumns().add(ticketCol("№","id",70));t.getColumns().add(ticketCol("Покупатель","username",130));t.getColumns().add(ticketCol("Место","seat",110));
        TableColumn<Ticket,String> ev=new TableColumn<>("Мероприятие");ev.setCellValueFactory(c->{TheatreEvent e=service.findEvent(c.getValue().getEventId());return new javafx.beans.property.SimpleStringProperty(e==null?"—":e.getTitle());});ev.setPrefWidth(230);t.getColumns().add(ev);
        t.getColumns().add(ticketCol("Цена","price",100));
        TableColumn<Ticket,String> status=new TableColumn<>("Статус");status.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().isReturned()?"Возвращён":"Действует"));t.getColumns().add(status);
        Runnable refresh=()->{List<Ticket> list=staff()?service.tickets():service.userTickets(currentUser.getUsername());t.setItems(FXCollections.observableArrayList(list));};refresh.run();
        Button refund=new Button("Вернуть билет");refund.setOnAction(e->{Ticket x=t.getSelectionModel().getSelectedItem();if(x==null)return;if(!staff()&&!x.getUsername().equals(currentUser.getUsername()))return;if(confirm("Оформить возврат билета №"+x.getId()+"?")){if(service.refund(x))info("Возврат","Билет возвращён, место снова свободно.");else error("Возврат невозможен","Мероприятие уже началось или билет уже возвращён.");refresh.run();}});
        return page(new Label("Проданные билеты"),t,refund);
    }
    private TableColumn<Ticket,String> ticketCol(String title,String field,int width){TableColumn<Ticket,String>c=new TableColumn<>(title);c.setCellValueFactory(new PropertyValueFactory<>(field));c.setPrefWidth(width);return c;}

    private void purchase(TheatreEvent event){
        List<String> free=service.freeSeats(event);if(free.isEmpty()){info("Нет мест","На мероприятие не осталось свободных мест.");return;}
        ComboBox<String> seats=new ComboBox<>(FXCollections.observableArrayList(free));seats.getSelectionModel().selectFirst();
        Label price=new Label();
        Runnable updatePrice=()->price.setText(seats.getValue()==null?"Выберите место":String.format("Стоимость: %.2f ₽",service.priceForSeat(event,seats.getValue())));
        seats.valueProperty().addListener((o,a,b)->updatePrice.run());updatePrice.run();
        VBox box=new VBox(10,new Label("Мероприятие: "+event.getTitle()),new Label("Выберите свободное место:"),seats,price);box.setPadding(new Insets(12));
        Alert a=new Alert(Alert.AlertType.CONFIRMATION);a.setTitle("Покупка билета");a.setHeaderText("Оформление билета");a.getDialogPane().setContent(box);
        if(a.showAndWait().orElse(ButtonType.CANCEL)==ButtonType.OK){
            Ticket ticket=service.buy(event,currentUser.getUsername(),seats.getValue(),service.priceForSeat(event,seats.getValue()));
            if(ticket==null)error("Место занято","Обновите список мест и выберите другое.");
            else info("Покупка завершена","Билет №"+ticket.getId()+"\n"+event.getTitle()+"\n"+ticket.getSeat()+"\nЦена: "+ticket.getPrice()+" ₽");
        }
    }

    private VBox reviewsPane(){
        TableView<Review> t=new TableView<>();
        TableColumn<Review,String> event=new TableColumn<>("Спектакль");event.setCellValueFactory(c->{TheatreEvent e=service.findEvent(c.getValue().getEventId());return new javafx.beans.property.SimpleStringProperty(e==null?"—":e.getTitle());});event.setPrefWidth(200);
        TableColumn<Review,String> user=new TableColumn<>("Автор");user.setCellValueFactory(new PropertyValueFactory<>("username"));user.setPrefWidth(120);
        TableColumn<Review,String> rating=new TableColumn<>("Оценка");rating.setCellValueFactory(new PropertyValueFactory<>("rating"));rating.setPrefWidth(80);
        TableColumn<Review,String> body=new TableColumn<>("Отзыв");body.setCellValueFactory(new PropertyValueFactory<>("text"));body.setPrefWidth(500);
        t.getColumns().addAll(event,user,rating,body);t.setItems(FXCollections.observableArrayList(service.reviews()));
        Button add=new Button("Оставить отзыв");add.setDisable(currentUser.getRole()!=Role.VIEWER);
        add.setOnAction(e->{
            List<TheatreEvent> eligible=service.events().stream().filter(x->x.getType().equals("Спектакль")&&!x.getDateTime().isAfter(LocalDateTime.now())).toList();
            if(eligible.isEmpty()){info("Отзывы","Пока нет прошедших спектаклей.");return;}
            ChoiceDialog<TheatreEvent> choose=new ChoiceDialog<>(eligible.get(0),eligible);choose.setTitle("Новый отзыв");choose.setHeaderText("Выберите просмотренный спектакль");
            Optional<TheatreEvent> selected=choose.showAndWait();if(selected.isEmpty())return;
            TextInputDialog r=new TextInputDialog("5");r.setTitle("Оценка");r.setHeaderText("Введите оценку от 1 до 5");r.setContentText("Оценка:");
            Optional<String> score=r.showAndWait();if(score.isEmpty())return;
            TextInputDialog txt=new TextInputDialog();txt.setTitle("Отзыв");txt.setHeaderText("Поделитесь впечатлением");txt.setContentText("Текст:");
            Optional<String> text=txt.showAndWait();if(text.isEmpty())return;
            try{if(service.addReview(selected.get(),currentUser.getUsername(),Integer.parseInt(score.get()),text.get())){info("Отзыв","Спасибо! Отзыв сохранён.");t.setItems(FXCollections.observableArrayList(service.reviews()));}
                else error("Не удалось сохранить","Нужен действующий билет на этот спектакль; оценка должна быть от 1 до 5. Повторный отзыв не допускается.");}
            catch(NumberFormatException ex){error("Ошибка","Оценка должна быть числом от 1 до 5.");}
        });
        return page(new Label("Отзывы зрителей"),t,add);
    }

    private VBox usersPane(){
        TableView<UserAccount> t=new TableView<>();
        TableColumn<UserAccount,String> name=new TableColumn<>("Логин");name.setCellValueFactory(new PropertyValueFactory<>("username"));name.setPrefWidth(220);
        TableColumn<UserAccount,String> role=new TableColumn<>("Роль");role.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().getRole().title()));role.setPrefWidth(180);
        TableColumn<UserAccount,String> status=new TableColumn<>("Статус");status.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(c.getValue().isBlocked()?"Заблокирован":"Активен"));status.setPrefWidth(160);
        t.getColumns().addAll(name,role,status);t.setItems(FXCollections.observableArrayList(service.users()));
        Button toggle=new Button("Заблокировать / разблокировать");
        toggle.setOnAction(e->{UserAccount u=t.getSelectionModel().getSelectedItem();if(u==null)return;if(u.getUsername().equals(currentUser.getUsername())){error("Операция запрещена","Нельзя заблокировать собственную учётную запись.");return;}u.setBlocked(!u.isBlocked());service.save();t.refresh();});
        return page(new Label("Управление учётными записями"),t,toggle);
    }

    private VBox analyticsPane(){
        TableView<TheatreEvent> t=eventTable();
        TableColumn<TheatreEvent,String> sold=new TableColumn<>("Продано");sold.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(String.valueOf(service.soldCount(c.getValue().getId()))));sold.setPrefWidth(90);
        TableColumn<TheatreEvent,String> occupancy=new TableColumn<>("Заполняемость");occupancy.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty(String.format("%.1f%%",service.occupancy(c.getValue()))));occupancy.setPrefWidth(130);
        TableColumn<TheatreEvent,String> rating=new TableColumn<>("Средняя оценка");rating.setCellValueFactory(c->{double a=service.averageRating(c.getValue().getId());return new javafx.beans.property.SimpleStringProperty(a==0?"Нет оценок":String.format("%.2f",a));});rating.setPrefWidth(120);
        t.getColumns().addAll(sold,occupancy,rating);t.setItems(FXCollections.observableArrayList(service.events()));
        Label note=new Label("Показатели рассчитываются по текущим данным о продажах и отзывах.");
        return page(new Label("Популярность мероприятий"),t,note);
    }

    public static void main(String[] args){launch(args);}
}
