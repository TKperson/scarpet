__config() -> {
    'scope' -> 'global',
    'commands' -> {
        '<top> on <bottom>' -> _(t, b) -> stack(first_player(t), first_player(b)),
        'unstack <top>' -> _(t) -> unstack(first_player(t))
    },
    'arguments' -> {
        'top' -> {'type' -> 'players'},
        'bottom' -> {'type' -> 'players'}
    }
};

global_offset = 2.4;
global_stacks = {};   // top player name -> [bottom player name, seat entity]

first_player(x) -> (
    if(type(x) == 'list', x = x:0);
    if(type(x) == 'string', x = player(x));
    x
);

stack(top, bottom) -> (
    if(top == null || bottom == null, return(0));
    if(top == bottom, return(0));
    unstack(top);
    seat = spawn('armor_stand', pos(bottom) + [0, global_offset, 0],
        '{Invisible:1b,NoGravity:1b,Marker:1b,Silent:1b,Invulnerable:1b}');
    modify(top, 'mount', seat);
    global_stacks:query(top, 'name') = [query(bottom, 'name'), seat];
    1
);

unstack(top) -> (
    if(top == null, return(0));
    name = query(top, 'name');
    data = global_stacks:name;
    if(data != null,
        modify(data:1, 'remove');
        delete(global_stacks:name);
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
            modify(seat, 'remove');
            delete(global_stacks:name);
            continue()
        );
        modify(seat, 'pos', pos(bottom) + [0, global_offset, 0]);
        modify(seat, 'motion', 0, 0, 0);
        if(query(top, 'mount') == null, modify(top, 'mount', seat));
    )
);

__on_close() -> for(values(global_stacks), modify(_:1, 'remove'));
