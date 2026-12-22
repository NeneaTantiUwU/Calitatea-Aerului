package ro.calitateaaerului;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SensorController {

    private final SensorRepository sensors;

    SensorController(SensorRepository sensors) {
        this.sensors = sensors;
    }

    /** Punctele de date active, cu ultimele lor valori (contractul C-001). */
    @GetMapping("/api/sensors")
    List<Sensor> list() {
        return sensors.findActive();
    }
}
