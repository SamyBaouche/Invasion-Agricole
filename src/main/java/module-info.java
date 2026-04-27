module ca.qc.bdeb.sim.tp2invasionagricole {
    requires javafx.controls;
    requires javafx.fxml;


    opens ca.qc.bdeb.sim.tp2invasionagricole to javafx.fxml;
    exports ca.qc.bdeb.sim.tp2invasionagricole;
}