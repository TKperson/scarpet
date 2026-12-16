__config() -> {
    'scope' -> 'global',
    'commands' -> {
        '<top> on <bottom>' -> 'stack',
        'unstack <top>' -> 'unstack'
    },
    'arguments' -> {
        'top' -> {'type' -> 'players', 'single' -> true},
        'bottom' -> {'type' -> 'players', 'single' -> true}
    }
};

// seat height above the bottom player's feet. Tweak if the rider floats or sinks.
global_offset = 2.4;
global_stacks = {};   // top player name -> [bottom player name, seat entity]

stack(top, bottom) -> (
    unstack(top);
    seat = spawn('armor_stand', pos(bottom) + [0, global_offset, 0],
        '{Invisible:1b,NoGravity:1b,Marker:1b,Silent:1b,Invulnerable:1b}');
    modify(top, 'mount', seat);
    global_stacks:str(top) = [str(bottom), seat];
    1
);

unstack(top) -> (
    data = global_stacks:str(top);
    if(data != null,
        modify(data:1, 'remove');
        delete(global_stacks:str(top));
    );
    1
);

__on_tick() -> (
    for(pairs(global_stacks),
        [name, data] = _;
        top = player(name);
        bottom = player(data:0);
        seat = data:1;
        if(top == null || bottom == null,
            if(seat != null, modify(seat, 'remove'));
            delete(global_stacks:name);
            continue()
        );
        modify(seat, 'pos', pos(bottom) + [0, global_offset, 0]);
        modify(seat, 'motion', 0, 0, 0);
        // re-mount if they sneaked off
        if(query(top, 'mount') == null, modify(top, 'mount', seat));
    )
);

__on_close() -> for(values(global_stacks), if(_:1 != null, modify(_:1, 'remove')));
