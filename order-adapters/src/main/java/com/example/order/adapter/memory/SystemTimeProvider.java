package com.example.order.adapter.memory;
import com.example.order.application.port.TimeProvider;
import java.time.Clock;
public class SystemTimeProvider implements TimeProvider { public Clock clock() { return Clock.systemUTC(); } }
