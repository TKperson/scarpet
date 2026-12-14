// clicker.sc - spawns a bot that right-clicks at random intervals (in game ticks)

__config() -> {
    'scope' -> 'global',
    'commands' -> {
        'spawn'               -> 'spawn_bot',
        'start'               -> 'start',
        'stop'                -> 'stop',
        'kill'                -> 'kill_bot',
        'status'              -> 'status',
        'range <min_gt> <max_gt>' -> 'set_range',
        'name <bot_name>'     -> 'set_name'
    },
    'arguments' -> {
        'min_gt'   -> {'type' -> 'int', 'min' -> 1, 'max' -> 72000, 'suggest' -> [10]},
        'max_gt'   -> {'type' -> 'int', 'min' -> 1, 'max' -> 72000, 'suggest' -> [20]},
        'bot_name' -> {'type' -> 'term', 'suggest' -> ['ClickBot']}
    }
};

// ---- config (change defaults here or use /clicker range / name) ----
global_min = 10;
global_max = 20;
global_name = 'ClickBot';

// ---- state ----
global_running = false;
global_gen = 0; // bumped on every start/stop so stale scheduled clicks die off

set_range(lo, hi) -> (
    if(lo > hi, [lo, hi] = [hi, lo]);
    global_min = lo;
    global_max = hi;
    print(format('l Click interval set to ' + lo + ' - ' + hi + ' gt'));
);

set_name(n) -> (
    global_name = n;
    print(format('l Bot name set to ' + n));
);

// Spawns the bot at YOUR position, facing the way you're facing.
// Stand where you want the bot, run this, then step away.
spawn_bot() -> (
    p = player();
    if(player(global_name) != null,
        print(format('r ' + global_name + ' is already online'));
        return()
    );
    [x, y, z] = query(p, 'pos');
    yaw = query(p, 'yaw');
    pitch = query(p, 'pitch');
    dim = query(p, 'dimension');
    run('player ' + global_name + ' spawn at ' + x + ' ' + y + ' ' + z
        + ' facing ' + yaw + ' ' + pitch + ' in ' + dim);
    print(format('l Spawned ' + global_name + '. Use /clicker start'));
);

start() -> (
    if(player(global_name) == null,
        print(format('r Bot is not online, use /clicker spawn first'));
        return()
    );
    global_gen += 1;
    global_running = true;
    schedule(1, 'click', global_gen);
    print(format('l Clicking every ' + global_min + ' - ' + global_max + ' gt'));
);

stop() -> (
    global_running = false;
    global_gen += 1;
    print(format('l Stopped'));
);

kill_bot() -> (
    stop();
    run('player ' + global_name + ' kill');
);

status() -> print(
    'Bot: ' + global_name
    + ' | online: ' + (player(global_name) != null)
    + ' | running: ' + global_running
    + ' | range: ' + global_min + '-' + global_max + ' gt'
);

click(gen) -> (
    if(!global_running || gen != global_gen, return());
    if(player(global_name) == null,
        global_running = false;
        print(format('r Bot disappeared, stopping'));
        return()
    );
    run('player ' + global_name + ' use once');
    delay = global_min + floor(rand(global_max - global_min + 1)); // inclusive min..max
    schedule(delay, 'click', gen);
);

__on_close() -> (
    global_running = false;
    if(player(global_name) != null, run('player ' + global_name + ' kill'));
);
